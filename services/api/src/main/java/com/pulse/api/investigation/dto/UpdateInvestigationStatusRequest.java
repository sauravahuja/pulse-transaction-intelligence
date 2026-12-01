package com.pulse.api.investigation.dto;

import com.pulse.api.investigation.domain.InvestigationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateInvestigationStatusRequest(
        @NotNull
        InvestigationStatus newStatus,

        @NotBlank
        String performedBy

) {
}
