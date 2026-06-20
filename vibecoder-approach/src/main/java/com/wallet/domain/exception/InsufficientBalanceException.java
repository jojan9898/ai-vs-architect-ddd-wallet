package com.wallet.domain.exception;

import com.wallet.domain.model.Money;
import java.util.UUID;

public class InsufficientBalanceException extends RuntimeException {

    private final UUID accountId;
    private final Money balance;
    private final Money requestedAmount;

    public InsufficientBalanceException(UUID accountId, Money balance, Money requestedAmount) {
        super("Insufficient balance in account " + accountId
                + ": available " + balance.amount()
                + ", requested " + requestedAmount.amount());
        this.accountId = accountId;
        this.balance = balance;
        this.requestedAmount = requestedAmount;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public Money getBalance() {
        return balance;
    }

    public Money getRequestedAmount() {
        return requestedAmount;
    }
}
