package com.pulse.api.investigation.dto;

import com.pulse.api.investigation.domain.InvestigationAction;
import com.pulse.api.investigation.domain.InvestigationStatus;

import java.time.Instant;
import java.util.UUID;

public record InvestigationHistoryResponse(
        UUID id,
        InvestigationAction action,
        InvestigationStatus previousStatus,
        InvestigationStatus newStatus,
        String note,
        String performedBy,
        Instant createdAt
) {}