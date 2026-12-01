package com.pulse.api.investigation.repository;

import com.pulse.api.investigation.entity.TransactionInvestigationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface InvestigationRepository extends JpaRepository<TransactionInvestigationEntity, UUID>, JpaSpecificationExecutor<TransactionInvestigationEntity> {
    Optional<TransactionInvestigationEntity> findByTransaction_Id(UUID transactionId);

    boolean existsByTransaction_Id(UUID transactionId);
}