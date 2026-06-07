package recharge_client.persistence.repository;

import recharge_client.persistence.entity.RechargeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RechargeTransactionRepository 
extends JpaRepository<RechargeTransaction, UUID>{
    
}
