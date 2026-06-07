package recharge_client.messaging;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import recharge_client.service.RechargeProcessor;

@Component
@RequiredArgsConstructor
@Slf4j // for logs
public class RechargeWorker {

    private final RedisQueueService redisQueueService;

    private final ThreadPoolTaskExecutor executor;

    private final RechargeProcessor processor;

    @Scheduled(fixedDelay = 100) //to control the delay between the last thread and the next one
    public void pollQueue(){

        while(
            executor.getActiveCount() < 10 //control the maximun quatity of executors
        ){

            String transactionId =
                    redisQueueService.consume();

            if(transactionId == null){
                return;
            }

            executor.execute(() ->
                    processor.process(transactionId)
            );
        }
    }
}