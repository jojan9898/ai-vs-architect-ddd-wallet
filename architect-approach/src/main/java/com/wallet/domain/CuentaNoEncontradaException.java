package com.wallet.domain;

public class CuentaNoEncontradaException extends RuntimeException {

    private final Long cuentaId;

    public CuentaNoEncontradaException(Long cuentaId) {
        super("Cuenta no encontrada: id=" + cuentaId);
        this.cuentaId = cuentaId;
    }

    public Long getCuentaId() {
        return cuentaId;
    }
}
