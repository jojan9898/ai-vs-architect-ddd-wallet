package com.wallet.domain;

public final class CuentaBancaria {

    private final Long id;
    private final String titular;
    private final Dinero saldo;
    private final long version;

    public CuentaBancaria(Long id, String titular, Dinero saldo, long version) {
        this.id = id;
        this.titular = titular;
        this.saldo = saldo;
        this.version = version;
    }

    public CuentaBancaria retirar(Dinero monto) {
        if (!saldo.mayorOIgual(monto)) {
            throw new SaldoInsuficienteException(id, saldo, monto);
        }
        return new CuentaBancaria(id, titular, saldo.restar(monto), version);
    }

    public Long getId() {
        return id;
    }

    public String getTitular() {
        return titular;
    }

    public Dinero getSaldo() {
        return saldo;
    }

    public long getVersion() {
        return version;
    }
}
