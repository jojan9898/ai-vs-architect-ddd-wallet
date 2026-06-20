package com.wallet.infrastructure.controllers.dto;

import com.wallet.application.TransferUseCase;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferResponse(
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        BigDecimal sourceBalance,
        BigDecimal targetBalance) {

    public static TransferResponse from(TransferUseCase.TransferResult result) {
        return new TransferResponse(
                result.fromAccountId(),
                result.toAccountId(),
                result.amount().value(),
                result.sourceBalance().value(),
                result.targetBalance().value());
    }
}
