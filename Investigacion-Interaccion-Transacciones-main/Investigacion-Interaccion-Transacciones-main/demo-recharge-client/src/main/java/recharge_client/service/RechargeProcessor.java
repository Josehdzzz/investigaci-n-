package recharge_client.service;

import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import recharge_client.messaging.RedisQueueService;
import recharge_client.persistence.entity.RechargeTransaction;
import recharge_client.persistence.enums.TransactionStatus;
import recharge_client.persistence.repository.RechargeTransactionRepository;
import recharge_client.tcp.BankTcpClient;
import recharge_client.tcp.RechargeMessageBuilder;

@Service
@RequiredArgsConstructor
@Slf4j
public class RechargeProcessor {

    private final RechargeTransactionRepository repository;
    private final RechargeMessageBuilder builder;
    private final BankTcpClient bankTcpClient;
    private final RedisQueueService redisQueueService;
    private final ThreadPoolTaskExecutor rechargeExecutor;

        // MAX 10 concurrent transactions
    private final Semaphore semaphore =
            new Semaphore(10);

    @Async("rechargeExecutor")//define the method as asynchronous
    public void process(String transactionId){

        RechargeTransaction transaction = //get the transaction
                repository.findById(
                        UUID.fromString(transactionId)
                ).orElseThrow();

        try {
                //WAIT FOR AVAILABLE THREAD
            semaphore.acquire();

            log.info(
                "Transaction {} acquired slot. Available slots: {}",
                transactionId,
                semaphore.availablePermits()
            );

            transaction.setStatus(
                    TransactionStatus.PROCESSING
            );
            
            log.info(
                """
                Transaction {} status PROCESSING
                THREAD STATUS:
                Active Threads: {}
                Max Threads: {}
                Available Threads: {}
                Redis Queue: 
                Pending Requests: {}
                """,
                transactionId,
                rechargeExecutor.getActiveCount(),
                rechargeExecutor.getMaxPoolSize(),
                rechargeExecutor.getMaxPoolSize()
                        - rechargeExecutor.getActiveCount(),
                redisQueueService.getQueueSize()
            );

            repository.save(transaction);

            String message =
                    builder.build(transaction);

            String response =
                    bankTcpClient.processRecharge(
                            message
                    );

                    //manage the posibility of null response
            if(null == response){
                transaction.setStatus(
                        TransactionStatus.FAILED
                );

                //switch to manage diferent responses
            } else switch (response) {
                case "CONFIRMED" -> transaction.setStatus(
                            TransactionStatus.CONFIRMED
                    );
                case "TIMEOUT" -> {
                    retry(transaction); //in case of TIMEOUT
                    
                    return;
                }
                default -> transaction.setStatus(
                            TransactionStatus.FAILED
                    );
            }
            
            repository.save(transaction);

        } catch(Exception e){

            log.error(
                    "Processing error",
                    e
            );

            retry(transaction); //In case of TIMEOUT or TCP Error

        } finally {
                //RELEASE SLOT
            semaphore.release();

            log.info(
                "Transaction {} released slot. Available slots: {}",
                transactionId,
                semaphore.availablePermits()
            );
        }
    }

    private void retry(
            RechargeTransaction transaction
    ){

        int retries = transaction.getRetryCount(); //quantity of retries

        if(retries >= 3){

            transaction.setStatus(TransactionStatus.FAILED); //Exceed maximum quantity of retries

            log.info(
                """
                Transaction {} FAILED 
                Max retries:

                Redis QUEUE:
                Pending Requests: {}
                """,
                transaction.getId(),
                redisQueueService.getQueueSize()
            );

            repository.save(transaction);

            return;
        }

        transaction.setRetryCount(retries + 1 ); //Increment the retry

        transaction.setStatus(TransactionStatus.PENDING);

        log.info(
                "Transaction {} status PENDING", 
                transaction
        );

        repository.save(transaction);

        try { //manage the incremental delay
                long delay = (long)Math.pow(2,retries) * 15000;

                log.warn("Retrying transaction {} in {} ms",
                        transaction.getId(),
                        delay
                );

                Thread.sleep(delay);

        }catch(InterruptedException e){
                Thread.currentThread().interrupt();
        }
        log.warn(
                """
                Transaction {} scheduled for RETRY
                Retry Count: {}
                REDIS QUEUE:
                Pending Requests: {}
                """,
                transaction.getId(),
                transaction.getRetryCount(),
                redisQueueService.getQueueSize()
        );

        redisQueueService.publish(
                transaction.getId().toString()
        );
    }
}