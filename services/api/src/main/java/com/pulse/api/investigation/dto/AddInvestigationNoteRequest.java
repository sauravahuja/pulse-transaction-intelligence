package com.pulse.api.investigation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddInvestigationNoteRequest(
        @NotBlank(message = "Note cannot be empty")
        @Size(max = 5000, message = "Note cannot exceed 5000 characters")
        String note,

        @NotBlank(message = "Performed by is required")
        String performedBy
) {
}
