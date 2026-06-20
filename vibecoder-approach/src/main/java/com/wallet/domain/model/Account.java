package com.wallet.domain.model;

import com.wallet.domain.exception.InsufficientBalanceException;
import java.util.Objects;
import java.util.UUID;

public class Account {

    private final UUID id;
    private final String owner;
    private Money balance;
    private final Long version;

    public Account(UUID id, String owner, Money balance) {
        this(id, owner, balance, null);
    }

    public Account(UUID id, String owner, Money balance, Long version) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.owner = Objects.requireNonNull(owner, "owner must not be null");
        this.balance = Objects.requireNonNull(balance, "balance must not be null");
        this.version = version;
    }

    public void withdraw(Money amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("withdrawal amount must be positive: " + amount);
        }
        if (balance.isLessThan(amount)) {
            throw new InsufficientBalanceException(id, balance, amount);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void deposit(Money amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("deposit amount must be positive: " + amount);
        }
        this.balance = this.balance.add(amount);
    }

    public UUID getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public Money getBalance() {
        return balance;
    }

    public Long getVersion() {
        return version;
    }
}
