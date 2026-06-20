package com.wallet.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wallet.domain.exception.InsufficientBalanceException;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Account aggregate root")
class AccountTest {

    private static final UUID ID = UUID.randomUUID();

    private Account accountWithBalance(String balance) {
        return new Account(ID, "Alice", Money.of(balance));
    }

    @Nested
    @DisplayName("withdraw")
    class Withdraw {

        @Test
        void decreases_balance_when_sufficient() {
            Account a = accountWithBalance("1000.00");
            a.withdraw(Money.of("400.00"));
            assertThat(a.getBalance().amount()).isEqualByComparingTo("600.00");
        }

        @Test
        void throws_insufficient_balance_when_not_enough() {
            Account a = accountWithBalance("100.00");
            assertThatThrownBy(() -> a.withdraw(Money.of("200.00")))
                    .isInstanceOf(InsufficientBalanceException.class)
                    .hasMessageContaining("Insufficient");
        }

        @Test
        void allows_withdraw_of_exact_balance() {
            Account a = accountWithBalance("100.00");
            a.withdraw(Money.of("100.00"));
            assertThat(a.getBalance().amount()).isEqualByComparingTo("0.00");
        }

        @Test
        void throws_when_amount_is_zero() {
            Account a = accountWithBalance("100.00");
            assertThatThrownBy(() -> a.withdraw(Money.zero()))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void throws_when_amount_is_null() {
            Account a = accountWithBalance("100.00");
            assertThatThrownBy(() -> a.withdraw(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("deposit")
    class Deposit {

        @Test
        void increases_balance() {
            Account a = accountWithBalance("1000.00");
            a.deposit(Money.of("500.00"));
            assertThat(a.getBalance().amount()).isEqualByComparingTo("1500.00");
        }

        @Test
        void throws_when_amount_is_zero() {
            Account a = accountWithBalance("100.00");
            assertThatThrownBy(() -> a.deposit(Money.zero()))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void throws_when_amount_is_null() {
            Account a = accountWithBalance("100.00");
            assertThatThrownBy(() -> a.deposit(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("invariant: balance never negative")
    class BalanceInvariant {

        @Test
        void balance_never_negative_after_multiple_withdraws() {
            Account a = accountWithBalance("100.00");
            a.withdraw(Money.of("30.00"));
            a.withdraw(Money.of("20.00"));
            a.withdraw(Money.of("50.00"));
            assertThat(a.getBalance().amount()).isEqualByComparingTo("0.00");
            assertThatThrownBy(() -> a.withdraw(Money.of("1.00")))
                    .isInstanceOf(InsufficientBalanceException.class);
        }

        @Test
        void transfer_cycle_preserves_total_money() {
            Account alice = accountWithBalance("100.00");
            Account bob = new Account(UUID.randomUUID(), "Bob", Money.of("100.00"));
            Money totalBefore = alice.getBalance().add(bob.getBalance());

            alice.withdraw(Money.of("40.00"));
            bob.deposit(Money.of("40.00"));
            bob.withdraw(Money.of("60.00"));
            alice.deposit(Money.of("60.00"));

            Money totalAfter = alice.getBalance().add(bob.getBalance());
            assertThat(totalAfter.amount()).isEqualByComparingTo(totalBefore.amount());
            assertThat(alice.getBalance().amount()).isEqualByComparingTo(new BigDecimal("120.00"));
            assertThat(bob.getBalance().amount()).isEqualByComparingTo(new BigDecimal("80.00"));
        }
    }
}
