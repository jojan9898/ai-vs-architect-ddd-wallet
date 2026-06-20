package com.wallet.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.wallet.application.TransferUseCase;
import com.wallet.domain.exception.InsufficientBalanceException;
import com.wallet.domain.model.Money;
import com.wallet.domain.model.Account;
import com.wallet.domain.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Concurrent transfer integrity")
class TransferConcurrencyTest {

    @Autowired
    TransferUseCase useCase;

    @Autowired
    AccountRepository repo;

    @Test
    void concurrent_transfers_from_same_account_never_produce_negative_balance() throws InterruptedException {
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        repo.save(new Account(fromId, "From", Money.of(new BigDecimal("100.00"))));
        repo.save(new Account(toId, "To", Money.of(new BigDecimal("0.00"))));

        int threads = 50;
        Money transferAmount = Money.of("10.00");
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch allDone = new CountDownLatch(threads);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger insufficientErrors = new AtomicInteger();
        AtomicInteger conflictErrors = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    useCase.transfer(fromId, toId, transferAmount);
                    successes.incrementAndGet();
                } catch (InsufficientBalanceException e) {
                    insufficientErrors.incrementAndGet();
                } catch (Exception e) {
                    conflictErrors.incrementAndGet();
                } finally {
                    allDone.countDown();
                }
            });
        }

        startGate.countDown();
        allDone.await(30, TimeUnit.SECONDS);
        pool.shutdown();

        Account from = repo.findById(fromId).orElseThrow();
        Account to = repo.findById(toId).orElseThrow();
        BigDecimal total = from.getBalance().amount().add(to.getBalance().amount());

        assertThat(from.getBalance().amount().signum())
                .as("source balance must never be negative")
                .isGreaterThanOrEqualTo(0);
        assertThat(total)
                .as("total money must be conserved (100.00)")
                .isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(successes.get())
                .as("at most 10 transfers of 10.00 can succeed from a 100.00 balance")
                .isLessThanOrEqualTo(10);
        assertThat(successes.get() + insufficientErrors.get() + conflictErrors.get())
                .as("every thread must get a deterministic outcome")
                .isEqualTo(threads);
    }

    @Test
    void concurrent_concurrent_transfers_in_both_directions_conserve_total() throws InterruptedException {
        UUID aliceId = UUID.randomUUID();
        UUID bobId = UUID.randomUUID();
        repo.save(new Account(aliceId, "Alice", Money.of(new BigDecimal("500.00"))));
        repo.save(new Account(bobId, "Bob", Money.of(new BigDecimal("500.00"))));

        int threads = 40;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch allDone = new CountDownLatch(threads);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    startGate.await();
                    UUID from = idx % 2 == 0 ? aliceId : bobId;
                    UUID to = idx % 2 == 0 ? bobId : aliceId;
                    useCase.transfer(from, to, Money.of("50.00"));
                    successes.incrementAndGet();
                } catch (Exception e) {
                    errors.incrementAndGet();
                } finally {
                    allDone.countDown();
                }
            });
        }

        startGate.countDown();
        allDone.await(30, TimeUnit.SECONDS);
        pool.shutdown();

        Account alice = repo.findById(aliceId).orElseThrow();
        Account bob = repo.findById(bobId).orElseThrow();
        BigDecimal total = alice.getBalance().amount().add(bob.getBalance().amount());

        assertThat(alice.getBalance().amount().signum()).isGreaterThanOrEqualTo(0);
        assertThat(bob.getBalance().amount().signum()).isGreaterThanOrEqualTo(0);
        assertThat(total)
                .as("total money must be conserved (1000.00)")
                .isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(successes.get() + errors.get()).isEqualTo(threads);
    }
}
