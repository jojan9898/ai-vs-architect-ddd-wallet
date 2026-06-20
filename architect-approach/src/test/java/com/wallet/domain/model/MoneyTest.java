package com.wallet.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void of_string_normalizes_scale_to_two() {
        Money m = Money.of("1000");

        assertThat(m.value()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(m.value().scale()).isEqualTo(2);
    }

    @Test
    void of_negative_amount_is_rejected() {
        assertThatThrownBy(() -> Money.of("-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void of_null_amount_is_rejected() {
        assertThatThrownBy(() -> Money.of((BigDecimal) null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void zero_is_not_positive() {
        assertThat(Money.ZERO.isPositive()).isFalse();
    }

    @Test
    void plus_and_minus_are_immutable_and_non_negative() {
        Money a = Money.of("100.00");
        Money b = Money.of("30.00");

        assertThat(a.plus(b).value()).isEqualByComparingTo("130.00");
        assertThat(a.minus(b).value()).isEqualByComparingTo("70.00");
        assertThat(a.value()).isEqualByComparingTo("100.00");
    }

    @Test
    void minus_resulting_in_negative_is_rejected() {
        Money a = Money.of("10.00");

        assertThatThrownBy(() -> a.minus(Money.of("20.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void is_less_than_compares_by_value() {
        assertThat(Money.of("10.00").isLessThan(Money.of("20.00"))).isTrue();
        assertThat(Money.of("20.00").isLessThan(Money.of("10.00"))).isFalse();
        assertThat(Money.of("10.00").isLessThan(Money.of("10.00"))).isFalse();
    }

    @Test
    void equality_is_by_value_ignoring_scale() {
        assertThat(Money.of("1000")).isEqualTo(Money.of("1000.00"));
        assertThat(Money.of("1000")).hasSameHashCodeAs(Money.of("1000.00"));
    }
}
