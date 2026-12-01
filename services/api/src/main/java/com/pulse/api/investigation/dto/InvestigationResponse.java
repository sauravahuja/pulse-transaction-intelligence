package com.pulse.api.investigation.dto;

import com.pulse.api.investigation.domain.InvestigationStatus;
import com.pulse.api.transaction.domain.RiskLevel;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InvestigationResponse(
        UUID id,
        UUID transactionId,
        String transactionReference,
        BigDecimal amount,
        String currency,
        RiskLevel riskLevel,
        InvestigationStatus investigationStatus,
        String assignedTo,
        Instant createdAt,
        Instant updatedAt
) {
}
