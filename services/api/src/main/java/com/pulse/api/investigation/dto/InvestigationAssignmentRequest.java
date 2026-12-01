package com.pulse.api.investigation.dto;

import jakarta.validation.constraints.NotBlank;

public record InvestigationAssignmentRequest(
        @NotBlank(message = "Assigned investigator is required")
        String assignedTo,

        @NotBlank(message = "Performed by is required")
        String performedBy
) {
}
