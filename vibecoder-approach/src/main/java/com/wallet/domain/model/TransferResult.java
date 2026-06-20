package com.wallet.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferResult(
        UUID fromAccountId,
        UUID toAccountId,
        Money amount,
        Money fromBalance,
        Money toBalance
) {
    public static TransferResult of(Account from, Account to, Money amount) {
        return new TransferResult(
                from.getId(),
                to.getId(),
                amount,
                from.getBalance(),
                to.getBalance()
        );
    }

    public BigDecimal amountValue() {
        return amount.amount();
    }

    public BigDecimal fromBalanceValue() {
        return fromBalance.amount();
    }

    public BigDecimal toBalanceValue() {
        return toBalance.amount();
    }
}
