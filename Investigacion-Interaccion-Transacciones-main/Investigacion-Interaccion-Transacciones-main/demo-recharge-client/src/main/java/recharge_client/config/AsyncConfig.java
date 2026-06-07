package recharge_client.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

//Enable the asynchronous communication
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean
    public ThreadPoolTaskExecutor rechargeExecutor(){ //control concurrent consumers

        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor(); //define the Thread pool task

        executor.setCorePoolSize(10); //pool size

        executor.setMaxPoolSize(10); //max

        executor.setQueueCapacity(100); //queue max capacity, in the future to scale will probably needs to increase

        executor.setThreadNamePrefix(
                "recharge-worker-" //setting the prefix for the threads
        );

        executor.initialize();

        return executor;
    }
}
