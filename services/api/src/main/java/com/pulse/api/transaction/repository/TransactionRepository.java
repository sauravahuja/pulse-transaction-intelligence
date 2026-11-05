package com.pulse.api.transaction.repository;

import com.pulse.api.transaction.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID>, JpaSpecificationExecutor<TransactionEntity> {

    Optional<TransactionEntity> findByTransactionReference(String transactionReference);

    boolean existsByTransactionReference(String transactionReference);

    long countByAccountIdAndCreatedAtGreaterThanEqual(UUID accountId, Instant createdAt);
}
