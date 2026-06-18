package com.wallet.infrastructure.repository;

import com.wallet.domain.CuentaBancaria;
import com.wallet.domain.CuentaRepository;
import com.wallet.domain.Dinero;
import com.wallet.infrastructure.entity.CuentaJpaEntity;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class CuentaRepositoryImpl implements CuentaRepository {

    private final CuentaJpaRepository jpaRepository;

    public CuentaRepositoryImpl(CuentaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<CuentaBancaria> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public void save(CuentaBancaria cuenta) {
        CuentaJpaEntity entity = jpaRepository.findById(cuenta.getId())
                .orElseGet(() -> new CuentaJpaEntity(cuenta.getId(), cuenta.getTitular(), BigDecimal.ZERO));
        entity.setSaldo(cuenta.getSaldo().monto());
        jpaRepository.save(entity);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }

    private CuentaBancaria toDomain(CuentaJpaEntity entity) {
        long version = entity.getVersion() == null ? 0L : entity.getVersion();
        return new CuentaBancaria(entity.getId(), entity.getTitular(), Dinero.of(entity.getSaldo()), version);
    }
}
