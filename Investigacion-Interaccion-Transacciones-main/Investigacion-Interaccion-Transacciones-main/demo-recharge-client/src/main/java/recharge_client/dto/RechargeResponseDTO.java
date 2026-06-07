package recharge_client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RechargeResponseDTO(

    String transactionId,

    String status,

    Integer retryCount,

    BigDecimal amount,

    LocalDateTime createdAt,

    LocalDateTime updatedAt
){   
}
