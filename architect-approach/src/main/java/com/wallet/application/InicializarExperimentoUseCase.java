package com.wallet.application;

import com.wallet.domain.CuentaBancaria;
import com.wallet.domain.CuentaRepository;
import com.wallet.domain.Dinero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InicializarExperimentoUseCase {

    private static final Long CUENTA_EXPERIMENTO_ID = 1L;
    private static final Dinero SALDO_INICIAL = Dinero.of(1000L);

    private final CuentaRepository cuentaRepository;

    @Autowired
    public InicializarExperimentoUseCase(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional
    public Resultado ejecutar() {
        cuentaRepository.deleteAll();
        cuentaRepository.save(new CuentaBancaria(CUENTA_EXPERIMENTO_ID, "Experimento", SALDO_INICIAL, 0L));
        return new Resultado(CUENTA_EXPERIMENTO_ID, SALDO_INICIAL);
    }

    public record Resultado(Long cuentaId, Dinero saldoInicial) {
    }
}
