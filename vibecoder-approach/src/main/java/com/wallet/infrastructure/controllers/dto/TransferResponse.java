package com.wallet.infrastructure.controllers.dto;

import com.wallet.domain.model.TransferResult;
import java.math.BigDecimal;
import java.util.UUID;

public record TransferResponse(
        boolean success,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        BigDecimal fromBalance,
        BigDecimal toBalance
) {
    public static TransferResponse from(TransferResult result) {
        return new TransferResponse(
                true,
                result.fromAccountId(),
                result.toAccountId(),
                result.amountValue(),
                result.fromBalanceValue(),
                result.toBalanceValue()
        );
    }
}
