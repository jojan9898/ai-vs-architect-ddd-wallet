package com.wallet.infrastructure.seed;

import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Deterministic seed data. Fixed UUIDs so tests and load scripts (k6) can target
 * a known account without first discovering its id. Idempotent: re-running the
 * app will not overwrite existing accounts or reset their balances.
 */
@Component
public class AccountSeedData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AccountSeedData.class);

    public static final UUID ALICE_ID = UUID.fromString("c0a80001-0000-0000-0000-000000000001");
    public static final UUID BOB_ID = UUID.fromString("c0a80001-0000-0000-0000-000000000002");

    private static final Money SEED_BALANCE = Money.of("1000.00");

    private final AccountRepository repository;

    public AccountSeedData(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        seedIfAbsent(ALICE_ID, "Alice");
        seedIfAbsent(BOB_ID, "Bob");
    }

    private void seedIfAbsent(UUID id, String owner) {
        if (repository.findById(id).isEmpty()) {
            repository.save(new Account(id, owner, SEED_BALANCE));
            log.info("Seeded account {} for {} with balance {}", id, owner, SEED_BALANCE);
        }
    }
}
