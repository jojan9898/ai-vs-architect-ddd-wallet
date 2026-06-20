package com.wallet.domain.repository;

import com.wallet.domain.model.Account;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {
    Optional<Account> findById(UUID id);
    Account save(Account account);
    boolean existsById(UUID id);
}
