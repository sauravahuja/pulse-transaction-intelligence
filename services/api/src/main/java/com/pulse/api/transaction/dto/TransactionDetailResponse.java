package com.pulse.api.transaction.dto;

import com.pulse.api.risk.dto.RiskAssessmentResponse;
import com.pulse.api.transaction.domain.TransactionStatus;
import com.pulse.api.transaction.domain.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionDetailResponse(
        UUID id,
        String transactionReference,
        UUID accountId,
        BigDecimal amount,
        String currency,
        TransactionType transactionType,
        TransactionStatus status,
        Instant createdAt,
        RiskAssessmentResponse riskAssessment
) {
}