package com.wallet.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DineroTest {

    @Test
    void se_construye_con_escala_2_decimales() {
        Dinero d = Dinero.of(new BigDecimal("100.006"));

        assertThat(d.monto()).isEqualByComparingTo(new BigDecimal("100.01"));
    }

    @Test
    void redondea_con_bankers_rounding_hacia_el_par_cercano() {
        // HALF_EVEN es el estandar financiero: redondea al par mas cercano en empate.
        assertThat(Dinero.of(new BigDecimal("100.005")).monto()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(Dinero.of(new BigDecimal("100.015")).monto()).isEqualByComparingTo(new BigDecimal("100.02"));
    }

    @Test
    void restar_devuelve_nuevo_dinero_sin_mutar_el_original() {
        Dinero original = Dinero.of(100);
        Dinero otro = Dinero.of(30);

        Dinero resultado = original.restar(otro);

        assertThat(resultado.monto()).isEqualByComparingTo(new BigDecimal("70.00"));
        assertThat(original.monto()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void sumar_acumula_correctamente() {
        Dinero a = Dinero.of(10);
        Dinero b = Dinero.of(20);

        Dinero r = a.sumar(b);

        assertThat(r.monto()).isEqualByComparingTo(new BigDecimal("30.00"));
    }

    @Test
    void mayorOIgual_funciona_por_valor_no_por_escala() {
        assertThat(Dinero.of(new BigDecimal("10")).mayorOIgual(Dinero.of(new BigDecimal("10.00")))).isTrue();
        assertThat(Dinero.of(new BigDecimal("10.00")).mayorOIgual(Dinero.of(new BigDecimal("9.99")))).isTrue();
        assertThat(Dinero.of(new BigDecimal("1")).mayorOIgual(Dinero.of(new BigDecimal("2")))).isFalse();
    }

    @Test
    void lanza_npe_si_el_monto_es_null() {
        assertThatThrownBy(() -> Dinero.of((BigDecimal) null))
                .isInstanceOf(NullPointerException.class);
    }
}
