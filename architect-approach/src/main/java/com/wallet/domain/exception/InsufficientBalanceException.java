package com.wallet.domain.exception;

import com.wallet.domain.model.Money;

import java.util.UUID;

/**
 * Domain exception raised by the Account aggregate when a debit would drive the
 * balance below zero. Belongs to the domain so the rule is co-located with the
 * invariant it protects.
 */
public class InsufficientBalanceException extends RuntimeException {

    private final UUID accountId;
    private final Money balance;
    private final Money requested;

    public InsufficientBalanceException(UUID accountId, Money balance, Money requested) {
        super("Insufficient balance in account " + accountId
                + ": available=" + balance + ", requested=" + requested);
        this.accountId = accountId;
        this.balance = balance;
        this.requested = requested;
    }

    public UUID accountId() {
        return accountId;
    }

    public Money balance() {
        return balance;
    }

    public Money requested() {
        return requested;
    }
}
