package com.pulse.api.risk.domain;

import com.pulse.api.transaction.domain.RiskLevel;

import java.util.List;

public record RiskEvaluationResult(
        int riskScore,
        RiskLevel riskLevel,
        List<RiskRuleResult> triggeredRules
) {
    public RiskEvaluationResult {
        triggeredRules = List.copyOf(triggeredRules);
    }
}
