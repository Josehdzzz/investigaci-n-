package recharge_client.messaging;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisQueueService {

    private static final String QUEUE_NAME = //define the queue 
            "recharge_queue";

    private final StringRedisTemplate redisTemplate; //definition of the redisTemplate

    public void publish(String transactionId){

        redisTemplate.opsForList() //insertion in queue
                .leftPush(
                        QUEUE_NAME,
                        transactionId
        );

        Long queueSize = redisTemplate.opsForList()
                .size(QUEUE_NAME); //queue size

        log.info(
                "Transaction added to Redis queue: {} | Queue Size: {}",
                transactionId,
                queueSize
        );

    }

    public String consume(){

        String transactionId = redisTemplate.opsForList() //queue extraction
                .rightPop(QUEUE_NAME);

        Long queueSize = redisTemplate.opsForList().
                size(QUEUE_NAME);
        
        log.info(
                "Transaction consumed for Redis queue: {} | Queue Size: {}",
                transactionId,
                queueSize
        );

        return transactionId;
    }

    public Long getQueueSize(){//method to define queueSize
        return redisTemplate.opsForList()
                .size(QUEUE_NAME);
    }
}