package com.wallet.infrastructure.jpa;

import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter: implements the domain port using Spring Data JPA.
 * Maps between the JPA entity (persistence shape) and the domain Account.
 */
@Repository
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpaRepository;

    public AccountRepositoryAdapter(AccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpaRepository.findById(id).map(AccountRepositoryAdapter::toDomain);
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = jpaRepository.findById(account.id())
                .orElseGet(() -> new AccountEntity(
                        account.id(), account.owner(), account.balance().value(), null));
        entity.setOwner(account.owner());
        entity.setBalance(account.balance().value());
        AccountEntity saved = jpaRepository.save(entity);
        account.setVersion(saved.getVersion() == null ? 0L : saved.getVersion());
        return account;
    }

    private static Account toDomain(AccountEntity entity) {
        Account account = new Account(
                entity.getId(),
                entity.getOwner(),
                Money.of(entity.getBalance()));
        account.setVersion(entity.getVersion() == null ? 0L : entity.getVersion());
        return account;
    }
}
