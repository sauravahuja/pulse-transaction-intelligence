package com.pulse.api.risk.engine;

import com.pulse.api.risk.domain.RiskEvaluationResult;
import com.pulse.api.risk.domain.RiskRuleResult;
import com.pulse.api.transaction.domain.RiskLevel;
import com.pulse.api.transaction.entity.TransactionEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RiskEngine {

    private final List<RiskRule> riskRules;

    public RiskEngine(List<RiskRule> riskRules) {
        this.riskRules = List.copyOf(riskRules);
    }

    public RiskEvaluationResult evaluate(TransactionEntity transaction) {
        List<RiskRuleResult> triggeredRules = riskRules.stream()
                .map(riskRule -> riskRule.evaluate(transaction))
                .flatMap(Optional::stream)
                .toList();

        int totalScore = triggeredRules.stream()
                .mapToInt(RiskRuleResult::scoreContribution)
                .sum();

        int riskScore = Math.min(totalScore, 100);

        RiskLevel riskLevel = determineRiskLevel(riskScore);
        return new RiskEvaluationResult(riskScore, riskLevel, triggeredRules);
    }

    private RiskLevel determineRiskLevel(int score) {

        if (score >= 75) {
            return RiskLevel.CRITICAL;
        }

        if (score >= 50) {
            return RiskLevel.HIGH;
        }

        if (score >= 25) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }
}
