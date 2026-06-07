package recharge_client.tcp;

import recharge_client.persistence.entity.RechargeTransaction;
import org.springframework.stereotype.Component;

@Component
public class RechargeMessageBuilder {
    
    public String build(RechargeTransaction transaction){
        
        return 
            "R" +  //Recharge method

            transaction.getServiceId() +  //Service Id

            String.format("%032d", transaction.getUserId()) + //User Id

            String.format("%025d", Long.parseLong(transaction.getPhoneNumber())) + //phone number
            
            String.format("%011d", transaction.getAmount().multiply(java.math.BigDecimal.valueOf(100)).longValue()//amount
        );
    }
}
