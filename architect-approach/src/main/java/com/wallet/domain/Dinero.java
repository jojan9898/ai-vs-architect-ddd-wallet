package com.wallet.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Dinero(BigDecimal monto) {

    private static final int ESCALA = 2;
    private static final RoundingMode MODO = RoundingMode.HALF_EVEN;

    public Dinero {
        Objects.requireNonNull(monto, "El monto no puede ser null");
        monto = monto.setScale(ESCALA, MODO);
    }

    public static Dinero of(BigDecimal monto) {
        return new Dinero(monto);
    }

    public static Dinero of(long valor) {
        return new Dinero(BigDecimal.valueOf(valor));
    }

    public Dinero sumar(Dinero otro) {
        return new Dinero(monto.add(otro.monto));
    }

    public Dinero restar(Dinero otro) {
        return new Dinero(monto.subtract(otro.monto));
    }

    public boolean mayorOIgual(Dinero otro) {
        return monto.compareTo(otro.monto) >= 0;
    }

    public boolean esPositivo() {
        return monto.compareTo(BigDecimal.ZERO) > 0;
    }
}
