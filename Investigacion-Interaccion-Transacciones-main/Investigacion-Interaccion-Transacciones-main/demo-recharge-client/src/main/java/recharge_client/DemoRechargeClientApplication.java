package recharge_client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DemoRechargeClientApplication {

	public static void main(String[] args) {
		SpringApplication.run(
			DemoRechargeClientApplication.class
			, args
		);
	}
}
