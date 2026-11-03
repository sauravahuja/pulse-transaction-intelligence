package com.pulse.api.transaction.dto;

import com.pulse.api.transaction.domain.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionRequest(
        @NotBlank(message = "Transaction reference is required")
        @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
        String transactionReference,

        @NotNull(message = "Account ID is required")
        UUID accountId,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.0001", message = "Amount must be greater than zero")
        @Digits(integer = 15, fraction = 4, message = "Amount must have at most 15 integer digits and 4 decimal places")
        BigDecimal amount,

        @NotBlank(message = "Currency is required")
        @Pattern(regexp = "(?i)^[A-Z]{3}$", message = "Currency must be a 3-letter code")
        String currency,

        @NotNull(message = "Transaction type is required")
        TransactionType transactionType
) {

}
