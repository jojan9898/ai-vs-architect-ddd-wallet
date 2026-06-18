package com.wallet.application;

import com.wallet.domain.CuentaBancaria;
import com.wallet.domain.CuentaNoEncontradaException;
import com.wallet.domain.CuentaRepository;
import com.wallet.domain.Dinero;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RetirarUseCase {

    private final CuentaRepository cuentaRepository;

    public RetirarUseCase(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional
    public void ejecutar(Long id, Dinero monto) {
        CuentaBancaria cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
        CuentaBancaria actualizada = cuenta.retirar(monto);
        cuentaRepository.save(actualizada);
    }
}
