package com.wallet.infrastructure.controllers.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequest(
        @NotNull(message = "fromAccountId is required") UUID fromAccountId,
        @NotNull(message = "toAccountId is required") UUID toAccountId,
        @NotNull(message = "amount is required") @Positive(message = "amount must be positive") BigDecimal amount
) {
}
