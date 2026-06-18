package com.wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuentaService {

    private static final Long CUENTA_EXPERIMENTO_ID = 1L;
    private static final Double SALDO_INICIAL = 1000.0;

    private final CuentaRepository cuentaRepository;

    public CuentaService(CuentaRepository cuentaRepository) {
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional
    public void retirar(Long id, Double monto) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
        if (cuenta.getSaldo() < monto) {
            throw new SaldoInsuficienteException(id);
        }
        cuenta.setSaldo(cuenta.getSaldo() - monto);
        cuentaRepository.save(cuenta);
    }

    @Transactional
    public void inicializarExperimento() {
        cuentaRepository.deleteAll();
        cuentaRepository.flush();
        cuentaRepository.save(new Cuenta(CUENTA_EXPERIMENTO_ID, "Experimento", SALDO_INICIAL));
    }

    @Transactional(readOnly = true)
    public Double saldo(Long id) {
        return cuentaRepository.findById(id)
                .map(Cuenta::getSaldo)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
    }
}
