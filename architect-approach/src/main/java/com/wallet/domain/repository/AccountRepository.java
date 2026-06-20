package com.wallet.domain.repository;

import com.wallet.domain.model.Account;

import java.util.Optional;
import java.util.UUID;

/**
 * Port: the domain's view of persistence. No JPA, no Spring annotations.
 * The adapter lives in infrastructure.
 */
public interface AccountRepository {

    Optional<Account> findById(UUID id);

    Account save(Account account);
}
