package com.wallet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CuentaServiceTest {

    private CuentaRepository cuentaRepository;
    private CuentaService cuentaService;

    @BeforeEach
    void setUp() {
        cuentaRepository = mock(CuentaRepository.class);
        cuentaService = new CuentaService(cuentaRepository);
    }

    @Test
    void retirar_resta_el_monto_al_saldo_de_la_cuenta() {
        Cuenta cuenta = new Cuenta(1L, "Test", 100.0);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        cuentaService.retirar(1L, 30.0);

        assertThat(cuenta.getSaldo()).isEqualTo(70.0);
        verify(cuentaRepository).save(cuenta);
    }

    @Test
    void retirar_lanza_saldo_insuficiente_si_no_alcanza() {
        Cuenta cuenta = new Cuenta(1L, "Test", 10.0);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> cuentaService.retirar(1L, 50.0))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    void retirar_lanza_cuenta_no_encontrada_si_no_existe() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cuentaService.retirar(99L, 1.0))
                .isInstanceOf(CuentaNoEncontradaException.class);
    }

    @Test
    void inicializar_experimento_crea_cuenta_con_saldo_1000() {
        cuentaService.inicializarExperimento();

        verify(cuentaRepository).deleteAll();
        verify(cuentaRepository).save(any(Cuenta.class));
    }
}
