package com.wallet.infrastructure.jpa;

import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpa;

    AccountRepositoryAdapter(AccountJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = new AccountEntity();
        entity.setId(account.getId());
        entity.setOwner(account.getOwner());
        entity.setBalance(account.getBalance().amount());
        entity.setVersion(account.getVersion());
        AccountEntity saved = jpa.save(entity);
        return toDomain(saved);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpa.existsById(id);
    }

    private Account toDomain(AccountEntity entity) {
        return new Account(
                entity.getId(),
                entity.getOwner(),
                Money.of(entity.getBalance()),
                entity.getVersion()
        );
    }
}
