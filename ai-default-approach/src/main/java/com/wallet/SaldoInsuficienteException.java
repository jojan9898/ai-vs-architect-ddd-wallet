package com.wallet;

public class SaldoInsuficienteException extends RuntimeException {

    private final Long cuentaId;

    public SaldoInsuficienteException(Long cuentaId) {
        super("Saldo insuficiente en la cuenta: id=" + cuentaId);
        this.cuentaId = cuentaId;
    }

    public Long getCuentaId() {
        return cuentaId;
    }
}
