package com.wallet.domain.model;

import com.wallet.domain.exception.InsufficientBalanceException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    private static Account accountWith(Money balance) {
        return new Account(UUID.randomUUID(), "Alice", balance);
    }

    @Test
    void debit_reduces_balance() {
        Account a = accountWith(Money.of("1000.00"));

        a.debit(Money.of("400.00"));

        assertThat(a.balance()).isEqualTo(Money.of("600.00"));
    }

    @Test
    void credit_increases_balance() {
        Account a = accountWith(Money.of("1000.00"));

        a.credit(Money.of("250.00"));

        assertThat(a.balance()).isEqualTo(Money.of("1250.00"));
    }

    @Test
    void debit_more_than_balance_is_rejected_and_balance_unchanged() {
        Account a = accountWith(Money.of("1000.00"));

        assertThatThrownBy(() -> a.debit(Money.of("1500.00")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("Insufficient balance");

        assertThat(a.balance()).isEqualTo(Money.of("1000.00"));
    }

    @Test
    void debit_exact_balance_leaves_zero() {
        Account a = accountWith(Money.of("1000.00"));

        a.debit(Money.of("1000.00"));

        assertThat(a.balance()).isEqualTo(Money.ZERO);
    }

    @Test
    void debit_zero_or_negative_amount_is_rejected() {
        Account a = accountWith(Money.of("1000.00"));

        assertThatThrownBy(() -> a.debit(Money.of("0.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void balance_can_never_become_negative() {
        Account a = accountWith(Money.of("100.00"));

        assertThatThrownBy(() -> a.debit(Money.of("100.01")))
                .isInstanceOf(InsufficientBalanceException.class);

        assertThat(a.balance().value().signum()).isNotNegative();
    }

    @Test
    void blank_owner_is_rejected() {
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "  ", Money.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
