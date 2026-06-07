package recharge_client.persistence.entity;

import recharge_client.persistence.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "recharge_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeTransaction {
    
    @Id
    private UUID id;

    private String serviceId;

    private Long userId;

    private String phoneNumber;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Integer retryCount;

}
