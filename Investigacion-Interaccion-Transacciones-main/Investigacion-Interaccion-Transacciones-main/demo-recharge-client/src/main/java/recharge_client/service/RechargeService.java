package recharge_client.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import recharge_client.dto.RechargeRequestDTO;
import recharge_client.dto.RechargeResponseCreatedDTO;
import recharge_client.dto.RechargeResponseDTO;
import recharge_client.messaging.RedisQueueService;
import recharge_client.persistence.entity.RechargeTransaction;
import recharge_client.persistence.enums.TransactionStatus;
import recharge_client.persistence.repository.RechargeTransactionRepository;


@Service
@RequiredArgsConstructor
public class RechargeService {
    
    private final RechargeTransactionRepository repository;

    private final RedisQueueService redisQueueService;

    public RechargeResponseCreatedDTO recharge(
        RechargeRequestDTO request
    ){

        UUID transactionId = UUID.randomUUID();

        RechargeTransaction transaction = 
            RechargeTransaction.builder()
            .id(transactionId)
            .serviceId(request.serviceId())
            .userId(request.userId())
            .phoneNumber(request.phoneNumber())
            .amount(request.amount())
            .status(TransactionStatus.PENDING)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .retryCount(0)
            .build();

        repository.save(transaction);

        redisQueueService.publish(
            transactionId.toString()
        );

        return new RechargeResponseCreatedDTO(
            transactionId.toString(),
            transaction.getStatus().name()            
        );
    }

    public RechargeResponseDTO getTransaction(String transactionId){
        RechargeTransaction transaction = 
            repository.findById(
                UUID.fromString(transactionId)
            ).orElseThrow();
        
        return new RechargeResponseDTO(
            transaction.getId().toString(),
            transaction.getStatus().name(),
            transaction.getRetryCount(),
            transaction.getAmount(),
            transaction.getCreatedAt(),
            transaction.getUpdatedAt()
        );
    }

    public List<RechargeResponseDTO> getAllTransactions(){

        return repository.findAll()
            .stream()
            .map(transaction -> 
                new RechargeResponseDTO(
                    transaction.getId().toString(),
                    transaction.getStatus().name(),
                    transaction.getRetryCount(),
                    transaction.getAmount(),
                    transaction.getCreatedAt(),
                    transaction.getUpdatedAt()
                )
            )
            .toList();
    }
}
