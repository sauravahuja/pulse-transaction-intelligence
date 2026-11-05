package com.pulse.api.risk.dto;

public record RiskRuleHitResponse(
        String ruleCode,
        String ruleName,
        Integer scoreContribution,
        String explanation
) {
}