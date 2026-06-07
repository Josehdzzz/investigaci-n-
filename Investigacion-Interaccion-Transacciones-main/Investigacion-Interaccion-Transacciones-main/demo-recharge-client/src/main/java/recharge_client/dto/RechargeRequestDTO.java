package recharge_client.dto;

import java.math.BigDecimal;

public record RechargeRequestDTO(
    
    Long userId,

    String serviceId,

    String phoneNumber,

    BigDecimal amount
){}
