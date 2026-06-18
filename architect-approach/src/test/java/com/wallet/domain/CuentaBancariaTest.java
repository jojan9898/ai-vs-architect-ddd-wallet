package com.wallet.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuentaBancariaTest {

    @Test
    void retirar_devuelve_nueva_cuenta_con_saldo_actualizado() {
        CuentaBancaria cuenta = new CuentaBancaria(1L, "Test", Dinero.of(100), 0L);

        CuentaBancaria actualizada = cuenta.retirar(Dinero.of(30));

        assertThat(actualizada.getSaldo().monto()).isEqualByComparingTo(new BigDecimal("70.00"));
    }

    @Test
    void retirar_es_inmutable_no_modifica_la_cuenta_original() {
        CuentaBancaria cuenta = new CuentaBancaria(1L, "Test", Dinero.of(100), 0L);

        cuenta.retirar(Dinero.of(30));

        assertThat(cuenta.getSaldo().monto()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void retirar_preserva_id_y_version_porque_el_persistencia_lo_manejara() {
        CuentaBancaria cuenta = new CuentaBancaria(1L, "Test", Dinero.of(100), 5L);

        CuentaBancaria actualizada = cuenta.retirar(Dinero.of(10));

        assertThat(actualizada.getId()).isEqualTo(1L);
        assertThat(actualizada.getVersion()).isEqualTo(5L);
    }

    @Test
    void retirar_lanza_saldo_insuficiente_si_no_alcanza() {
        CuentaBancaria cuenta = new CuentaBancaria(1L, "Test", Dinero.of(10), 0L);

        assertThatThrownBy(() -> cuenta.retirar(Dinero.of(50)))
                .isInstanceOf(SaldoInsuficienteException.class)
                .satisfies(ex -> {
                    SaldoInsuficienteException s = (SaldoInsuficienteException) ex;
                    assertThat(s.getCuentaId()).isEqualTo(1L);
                });
    }

    @Test
    void retirar_el_saldo_exacto_deja_saldo_en_cero() {
        CuentaBancaria cuenta = new CuentaBancaria(1L, "Test", Dinero.of(50), 0L);

        CuentaBancaria actualizada = cuenta.retirar(Dinero.of(50));

        assertThat(actualizada.getSaldo().monto()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
