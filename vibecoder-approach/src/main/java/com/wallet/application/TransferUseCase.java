package com.wallet.application;

import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.exception.InsufficientBalanceException;
import com.wallet.domain.exception.SameAccountTransferException;
import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.model.TransferResult;
import com.wallet.domain.repository.AccountRepository;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferUseCase {

    private final AccountRepository repo;

    public TransferUseCase(AccountRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public TransferResult transfer(UUID fromId, UUID toId, Money amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("transfer amount must be positive: " + amount);
        }
        if (fromId.equals(toId)) {
            throw new SameAccountTransferException();
        }

        Account from = repo.findById(fromId)
                .orElseThrow(() -> new AccountNotFoundException(fromId));
        Account to = repo.findById(toId)
                .orElseThrow(() -> new AccountNotFoundException(toId));

        from.withdraw(amount);
        to.deposit(amount);

        repo.save(from);
        repo.save(to);

        return TransferResult.of(from, to, amount);
    }
}
