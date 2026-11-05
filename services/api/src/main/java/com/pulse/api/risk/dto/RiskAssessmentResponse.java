package com.pulse.api.risk.dto;

import com.pulse.api.transaction.domain.RiskLevel;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RiskAssessmentResponse(
        UUID id,
        Integer riskScore,
        RiskLevel riskLevel,
        String engineVersion,
        Instant evaluatedAt,
        List<RiskRuleHitResponse> triggeredRules
) {
    public RiskAssessmentResponse {
        triggeredRules = List.copyOf(triggeredRules);
    }
}
