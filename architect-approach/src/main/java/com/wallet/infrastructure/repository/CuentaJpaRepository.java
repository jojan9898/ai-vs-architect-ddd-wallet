package com.wallet.infrastructure.repository;

import com.wallet.infrastructure.entity.CuentaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaJpaRepository extends JpaRepository<CuentaJpaEntity, Long> {
}
