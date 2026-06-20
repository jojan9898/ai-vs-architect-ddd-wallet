package com.wallet.domain.model;

import com.wallet.domain.exception.InsufficientBalanceException;

import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate Root. Owns the invariant: the balance can never be negative.
 * State changes go through behavior methods (debit/credit), never through setters.
 * Pure Java: no Spring, no JPA.
 */
public class Account {

    private final UUID id;
    private final String owner;
    private Money balance;
    private long version;

    public Account(UUID id, String owner, Money balance) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.owner = Objects.requireNonNull(owner, "owner must not be null");
        if (owner.isBlank()) {
            throw new IllegalArgumentException("owner must not be blank");
        }
        this.balance = Objects.requireNonNull(balance, "balance must not be null");
    }

    public UUID id() {
        return id;
    }

    public String owner() {
        return owner;
    }

    public Money balance() {
        return balance;
    }

    public long version() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    /**
     * Withdraws the given amount. The invariant lives HERE: if the amount exceeds
     * the balance the operation is rejected before any state changes.
     */
    public void debit(Money amount) {
        requirePositive(amount);
        if (balance.isLessThan(amount)) {
            throw new InsufficientBalanceException(id, balance, amount);
        }
        this.balance = this.balance.minus(amount);
    }

    /**
     * Deposits the given amount. Money is non-negative by construction.
     */
    public void credit(Money amount) {
        requirePositive(amount);
        this.balance = this.balance.plus(amount);
    }

    private void requirePositive(Money amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }
}
