package com.wallet.infrastructure.seed;

import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedData implements CommandLineRunner {

    public static final UUID ACCOUNT_ALICE = UUID.fromString("c0a80001-0000-0000-0000-000000000001");
    public static final UUID ACCOUNT_BOB = UUID.fromString("c0a80001-0000-0000-0000-000000000002");

    private static final Money INITIAL_BALANCE = Money.of(new BigDecimal("1000.00"));

    private final AccountRepository repo;

    public SeedData(AccountRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (!repo.existsById(ACCOUNT_ALICE)) {
            repo.save(new Account(ACCOUNT_ALICE, "Alice", INITIAL_BALANCE));
        }
        if (!repo.existsById(ACCOUNT_BOB)) {
            repo.save(new Account(ACCOUNT_BOB, "Bob", INITIAL_BALANCE));
        }
    }
}
