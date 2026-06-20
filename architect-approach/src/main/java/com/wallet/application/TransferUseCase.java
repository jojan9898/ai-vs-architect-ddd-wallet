package com.wallet.application;

import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.exception.SameAccountTransferException;
import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Use case: orchestrates a transfer between two accounts.
 * Contains NO business rules — those live in the Account aggregate.
 * The @Version field on the JPA entity makes the read-modify-write atomic:
 * if another transaction wins the race, the loser's flush throws
 * OptimisticLockingFailureException (mapped to 409 in the handler).
 */
@org.springframework.stereotype.Service
public class TransferUseCase {

    private final AccountRepository repository;

    public TransferUseCase(AccountRepository repository) {
        this.repository = repository;
    }

    @org.springframework.transaction.annotation.Transactional
    public TransferResult transfer(UUID fromId, UUID toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new SameAccountTransferException();
        }
        Money money = Money.of(amount);

        Account source = repository.findById(fromId)
                .orElseThrow(() -> new AccountNotFoundException(fromId));
        Account target = repository.findById(toId)
                .orElseThrow(() -> new AccountNotFoundException(toId));

        source.debit(money);
        target.credit(money);

        repository.save(source);
        repository.save(target);

        return new TransferResult(fromId, toId, money, source.balance(), target.balance());
    }

    public record TransferResult(UUID fromAccountId, UUID toAccountId, Money amount,
                                  Money sourceBalance, Money targetBalance) {
    }
}
