package com.wallet.domain;

import java.util.Optional;

public interface CuentaRepository {

    Optional<CuentaBancaria> findById(Long id);

    void save(CuentaBancaria cuenta);

    void deleteAll();
}
