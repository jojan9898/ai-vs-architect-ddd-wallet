package com.wallet.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Money value object")
class MoneyTest {

    @Nested
    @DisplayName("construction")
    class Construction {

        @Test
        void rejects_null_amount() {
            assertThatThrownBy(() -> new Money(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("null");
        }

        @Test
        void rejects_negative_amount() {
            assertThatThrownBy(() -> Money.of(new BigDecimal("-1.00")))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("negative");
        }

        @Test
        void zero_is_allowed() {
            Money zero = Money.zero();
            assertThat(zero.amount()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        void normalizes_scale_to_two_decimal_places() {
            Money m = Money.of(new BigDecimal("100.5"));
            assertThat(m.amount().scale()).isEqualTo(2);
            assertThat(m.amount()).isEqualByComparingTo("100.50");
        }
    }

    @Nested
    @DisplayName("arithmetic")
    class Arithmetic {

        @Test
        void add_returns_new_money_with_sum() {
            Money a = Money.of("100.00");
            Money b = Money.of("50.00");
            assertThat(a.add(b).amount()).isEqualByComparingTo("150.00");
        }

        @Test
        void subtract_returns_new_money_with_difference() {
            Money a = Money.of("100.00");
            Money b = Money.of("30.00");
            assertThat(a.subtract(b).amount()).isEqualByComparingTo("70.00");
        }

        @Test
        void add_is_immutable_original_unchanged() {
            Money a = Money.of("100.00");
            a.add(Money.of("50.00"));
            assertThat(a.amount()).isEqualByComparingTo("100.00");
        }
    }

    @Nested
    @DisplayName("comparison")
    class Comparison {

        @Test
        void isGreaterThanOrEqual() {
            Money h = Money.of("100.00");
            Money l = Money.of("50.00");
            Money e = Money.of("100.00");
            assertThat(h.isGreaterThanOrEqual(l)).isTrue();
            assertThat(h.isGreaterThanOrEqual(e)).isTrue();
            assertThat(l.isGreaterThanOrEqual(h)).isFalse();
        }

        @Test
        void isGreaterThan() {
            assertThat(Money.of("100.00").isGreaterThan(Money.of("50.00"))).isTrue();
            assertThat(Money.of("50.00").isGreaterThan(Money.of("100.00"))).isFalse();
            assertThat(Money.of("100.00").isGreaterThan(Money.of("100.00"))).isFalse();
        }

        @Test
        void isLessThan() {
            assertThat(Money.of("50.00").isLessThan(Money.of("100.00"))).isTrue();
            assertThat(Money.of("100.00").isLessThan(Money.of("50.00"))).isFalse();
        }

        @Test
        void isPositive() {
            assertThat(Money.of("0.01").isPositive()).isTrue();
            assertThat(Money.zero().isPositive()).isFalse();
        }
    }
}
