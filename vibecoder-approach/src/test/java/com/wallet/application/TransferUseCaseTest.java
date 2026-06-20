package com.wallet.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.exception.InsufficientBalanceException;
import com.wallet.domain.exception.SameAccountTransferException;
import com.wallet.domain.model.Account;
import com.wallet.domain.model.Money;
import com.wallet.domain.model.TransferResult;
import com.wallet.domain.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("TransferUseCase")
class TransferUseCaseTest {

    private static final UUID ALICE_ID = UUID.randomUUID();
    private static final UUID BOB_ID = UUID.randomUUID();

    @Mock
    AccountRepository repo;

    @InjectMocks
    TransferUseCase useCase;

    private Account account(UUID id, String balance) {
        return new Account(id, "owner", Money.of(balance), 0L);
    }

    @Nested
    @DisplayName("successful transfer")
    class Success {

        @Test
        void transfers_money_between_accounts() {
            Account alice = account(ALICE_ID, "1000.00");
            Account bob = account(BOB_ID, "1000.00");
            when(repo.findById(ALICE_ID)).thenReturn(Optional.of(alice));
            when(repo.findById(BOB_ID)).thenReturn(Optional.of(bob));
            when(repo.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

            TransferResult result = useCase.transfer(ALICE_ID, BOB_ID, Money.of("300.00"));

            assertThat(result.fromBalanceValue()).isEqualByComparingTo("700.00");
            assertThat(result.toBalanceValue()).isEqualByComparingTo("1300.00");
            verify(repo, times(1)).save(alice);
            verify(repo, times(1)).save(bob);
        }

        @Test
        void transfers_exact_balance() {
            Account alice = account(ALICE_ID, "100.00");
            Account bob = account(BOB_ID, "0.00");
            when(repo.findById(ALICE_ID)).thenReturn(Optional.of(alice));
            when(repo.findById(BOB_ID)).thenReturn(Optional.of(bob));
            when(repo.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

            TransferResult result = useCase.transfer(ALICE_ID, BOB_ID, Money.of("100.00"));

            assertThat(result.fromBalanceValue()).isEqualByComparingTo("0.00");
            assertThat(result.toBalanceValue()).isEqualByComparingTo("100.00");
        }
    }

    @Nested
    @DisplayName("rejection paths")
    class Rejection {

        @Test
        void rejects_insufficient_balance() {
            Account alice = account(ALICE_ID, "100.00");
            Account bob = account(BOB_ID, "1000.00");
            when(repo.findById(ALICE_ID)).thenReturn(Optional.of(alice));
            when(repo.findById(BOB_ID)).thenReturn(Optional.of(bob));

            assertThatThrownBy(() -> useCase.transfer(ALICE_ID, BOB_ID, Money.of("200.00")))
                    .isInstanceOf(InsufficientBalanceException.class);

            verify(repo, never()).save(any());
        }

        @Test
        void rejects_when_source_account_not_found() {
            when(repo.findById(ALICE_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> useCase.transfer(ALICE_ID, BOB_ID, Money.of("10.00")))
                    .isInstanceOf(AccountNotFoundException.class);

            verify(repo, never()).save(any());
        }

        @Test
        void rejects_when_target_account_not_found() {
            Account alice = account(ALICE_ID, "1000.00");
            when(repo.findById(ALICE_ID)).thenReturn(Optional.of(alice));
            when(repo.findById(BOB_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> useCase.transfer(ALICE_ID, BOB_ID, Money.of("10.00")))
                    .isInstanceOf(AccountNotFoundException.class);

            verify(repo, never()).save(any());
        }

        @Test
        void rejects_transfer_to_same_account() {
            assertThatThrownBy(() -> useCase.transfer(ALICE_ID, ALICE_ID, Money.of("10.00")))
                    .isInstanceOf(SameAccountTransferException.class);

            verify(repo, never()).save(any());
        }

        @Test
        void rejects_non_positive_amount() {
            assertThatThrownBy(() -> useCase.transfer(ALICE_ID, BOB_ID, Money.zero()))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(repo, never()).save(any());
        }
    }
}
