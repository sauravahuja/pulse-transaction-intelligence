package com.pulse.api.risk.repository;

import com.pulse.api.risk.entity.RiskEvaluationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiskEvaluationRepository extends JpaRepository<RiskEvaluationEntity, UUID> {
    List<RiskEvaluationEntity> findAllByTransaction_IdOrderByEvaluatedAtDesc(UUID transactionId);
    Optional<RiskEvaluationEntity> findFirstByTransaction_IdOrderByEvaluatedAtDesc(UUID transactionId);
}
