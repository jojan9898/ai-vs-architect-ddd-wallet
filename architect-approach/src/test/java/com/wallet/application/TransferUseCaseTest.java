package com.wallet.application;

import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.exception.InsufficientBalanceException;
import com.wallet.domain.exception.SameAccountTransferException;
import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TransferUseCaseTest {

    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();

    @Mock
    AccountRepository repository;

    @InjectMocks
    TransferUseCase useCase;

    @Test
    void successful_transfer_debits_source_credits_target_and_saves_both() {
        Account source = new Account(ALICE, "Alice", Money.of("1000.00"));
        Account target = new Account(BOB, "Bob", Money.of("1000.00"));
        when(repository.findById(ALICE)).thenReturn(Optional.of(source));
        when(repository.findById(BOB)).thenReturn(Optional.of(target));

        TransferUseCase.TransferResult result =
                useCase.transfer(ALICE, BOB, new BigDecimal("300.00"));

        assertThat(result.sourceBalance()).isEqualTo(Money.of("700.00"));
        assertThat(result.targetBalance()).isEqualTo(Money.of("1300.00"));
        verify(repository, times(1)).save(source);
        verify(repository, times(1)).save(target);
    }

    @Test
    void insufficient_balance_is_rejected_and_nothing_is_saved() {
        Account source = new Account(ALICE, "Alice", Money.of("100.00"));
        Account target = new Account(BOB, "Bob", Money.of("1000.00"));
        when(repository.findById(ALICE)).thenReturn(Optional.of(source));
        when(repository.findById(BOB)).thenReturn(Optional.of(target));

        assertThatThrownBy(() -> useCase.transfer(ALICE, BOB, new BigDecimal("500.00")))
                .isInstanceOf(InsufficientBalanceException.class);

        verify(repository, never()).save(any(Account.class));
    }

    @Test
    void transfer_to_same_account_is_rejected() {
        assertThatThrownBy(() -> useCase.transfer(ALICE, ALICE, new BigDecimal("10.00")))
                .isInstanceOf(SameAccountTransferException.class);

        verify(repository, never()).save(any(Account.class));
    }

    @Test
    void source_account_not_found_is_rejected() {
        when(repository.findById(ALICE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.transfer(ALICE, BOB, new BigDecimal("10.00")))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void target_account_not_found_is_rejected() {
        Account source = new Account(ALICE, "Alice", Money.of("1000.00"));
        when(repository.findById(ALICE)).thenReturn(Optional.of(source));
        when(repository.findById(BOB)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.transfer(ALICE, BOB, new BigDecimal("10.00")))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void non_positive_amount_is_rejected() {
        Account source = new Account(ALICE, "Alice", Money.of("1000.00"));
        Account target = new Account(BOB, "Bob", Money.of("1000.00"));
        when(repository.findById(ALICE)).thenReturn(Optional.of(source));
        when(repository.findById(BOB)).thenReturn(Optional.of(target));

        assertThatThrownBy(() -> useCase.transfer(ALICE, BOB, new BigDecimal("0.00")))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(any(Account.class));
    }
}
