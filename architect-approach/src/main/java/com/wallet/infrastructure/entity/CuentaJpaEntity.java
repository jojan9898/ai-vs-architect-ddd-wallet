package com.wallet.infrastructure.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

@Entity
@Table(name = "cuenta")
public class CuentaJpaEntity {

    @Id
    private Long id;

    private String titular;

    private BigDecimal saldo;

    @Version
    private Long version;

    protected CuentaJpaEntity() {
    }

    public CuentaJpaEntity(Long id, String titular, BigDecimal saldo) {
        this.id = id;
        this.titular = titular;
        this.saldo = saldo;
        this.version = 0L;
    }

    public Long getId() {
        return id;
    }

    public String getTitular() {
        return titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public Long getVersion() {
        return version;
    }
}
