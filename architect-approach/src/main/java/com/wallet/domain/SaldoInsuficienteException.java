package com.wallet.domain;

public class SaldoInsuficienteException extends RuntimeException {

    private final Long cuentaId;
    private final Dinero saldoActual;
    private final Dinero montoSolicitado;

    public SaldoInsuficienteException(Long cuentaId, Dinero saldoActual, Dinero montoSolicitado) {
        super("Saldo insuficiente en cuenta " + cuentaId
                + ": saldo=" + saldoActual + ", solicitado=" + montoSolicitado);
        this.cuentaId = cuentaId;
        this.saldoActual = saldoActual;
        this.montoSolicitado = montoSolicitado;
    }

    public Long getCuentaId() {
        return cuentaId;
    }

    public Dinero getSaldoActual() {
        return saldoActual;
    }

    public Dinero getMontoSolicitado() {
        return montoSolicitado;
    }
}
