package com.wallet.infrastructure;

import com.wallet.application.TransferUseCase;
import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import com.wallet.infrastructure.seed.AccountSeedData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves optimistic locking prevents lost updates under concurrent transfers.
 *
 * N threads transfer 1.00 from Alice to Bob, released simultaneously. With @Version
 * each successful debit requires winning the version race; every loser gets a VISIBLE
 * OptimisticLockingFailureException (the 409 path), never a silent overwrite.
 *
 * The invariant under test: the balance change must EXACTLY equal the number of
 * winning transfers. If a lost update (silent overwrite) had occurred, the books
 * would not balance — debits would vanish or balances would drift.
 */
@SpringBootTest
@ActiveProfiles("test")
class TransferConcurrencyTest {

    private static final int THREADS = 50;
    private static final BigDecimal AMOUNT = new BigDecimal("1.00");
    private static final BigDecimal SEED = new BigDecimal("1000.00");

    @Autowired
    TransferUseCase transferUseCase;

    @Autowired
    AccountRepository accountRepository;

    @Test
    void concurrent_transfers_never_lose_updates_and_conflicts_are_visible() throws InterruptedException {
        assertThat(balanceOf(AccountSeedData.ALICE_ID)).isEqualTo(Money.of("1000.00"));

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch ready = new CountDownLatch(THREADS);
        AtomicInteger wins = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);

        for (int i = 0; i < THREADS; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    transferUseCase.transfer(AccountSeedData.ALICE_ID, AccountSeedData.BOB_ID, AMOUNT);
                    wins.incrementAndGet();
                } catch (OptimisticLockingFailureException ex) {
                    conflicts.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        ready.await();
        start.countDown();
        pool.shutdown();
        boolean done = pool.awaitTermination(30, TimeUnit.SECONDS);
        assertThat(done).as("thread pool terminated in time").isTrue();

        BigDecimal aliceAfter = balanceOf(AccountSeedData.ALICE_ID).value();
        BigDecimal bobAfter = balanceOf(AccountSeedData.BOB_ID).value();

        assertThat(wins.get() + conflicts.get())
                .as("every thread either won or got a visible 409 — none silently lost")
                .isEqualTo(THREADS);
        assertThat(aliceAfter.signum())
                .as("invariant holds: balance never negative")
                .isNotNegative();
        assertThat(aliceAfter)
                .as("no lost update on debit side: Alice balance == 1000 - wins*amount")
                .isEqualByComparingTo(SEED.subtract(AMOUNT.multiply(BigDecimal.valueOf(wins.get()))));
        assertThat(bobAfter)
                .as("no lost update on credit side: Bob balance == 1000 + wins*amount")
                .isEqualByComparingTo(SEED.add(AMOUNT.multiply(BigDecimal.valueOf(wins.get()))));
        assertThat(conflicts.get())
                .as("at least one concurrency conflict was surfaced as 409")
                .isGreaterThan(0);
    }

    private Money balanceOf(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("seed account missing: " + id));
        return account.balance();
    }
}
