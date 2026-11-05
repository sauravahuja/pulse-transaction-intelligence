package com.pulse.api.risk.domain;

public record RiskRuleResult(
        String ruleCode,
        String ruleName,
        int scoreContribution,
        String explanation
) {}
