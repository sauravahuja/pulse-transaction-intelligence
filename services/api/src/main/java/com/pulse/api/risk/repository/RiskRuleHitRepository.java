package com.pulse.api.risk.repository;

import com.pulse.api.risk.entity.RiskRuleHitEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RiskRuleHitRepository extends JpaRepository<RiskRuleHitEntity, UUID> {

    List<RiskRuleHitEntity> findAllByRiskEvaluation_Id(UUID riskEvaluationId);
}
