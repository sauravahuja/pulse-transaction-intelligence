package com.pulse.api.risk.engine;

import com.pulse.api.risk.domain.RiskRuleResult;
import com.pulse.api.transaction.entity.TransactionEntity;

import java.util.Optional;

public interface RiskRule {
    Optional<RiskRuleResult> evaluate(TransactionEntity transaction);
}
