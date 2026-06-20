package com.wallet.infrastructure.controllers;

import com.wallet.application.TransferUseCase;
import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.exception.InsufficientBalanceException;
import com.wallet.domain.exception.SameAccountTransferException;
import com.wallet.domain.model.Money;
import com.wallet.domain.repository.AccountRepository;
import com.wallet.infrastructure.controllers.dto.TransferResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WalletController.class)
class WalletControllerTest {

    private static final String ALICE = "c0a80001-0000-0000-0000-000000000001";
    private static final String BOB = "c0a80001-0000-0000-0000-000000000002";

    @Autowired
    MockMvc mockMvc;

    @MockBean
    TransferUseCase transferUseCase;

    @MockBean
    AccountRepository accountRepository;

    @Test
    void successful_transfer_returns_200() throws Exception {
        when(transferUseCase.transfer(any(), any(), any())).thenReturn(
                new TransferUseCase.TransferResult(
                        java.util.UUID.fromString(ALICE),
                        java.util.UUID.fromString(BOB),
                        Money.of("300.00"),
                        Money.of("700.00"),
                        Money.of("1300.00")));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccountId":"%s","toAccountId":"%s","amount":300.00}
                                """.formatted(ALICE, BOB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceBalance").value(700.00))
                .andExpect(jsonPath("$.targetBalance").value(1300.00));
    }

    @Test
    void insufficient_balance_returns_400() throws Exception {
        when(transferUseCase.transfer(any(), any(), eq(new BigDecimal("500.00"))))
                .thenThrow(new InsufficientBalanceException(
                        java.util.UUID.fromString(ALICE), Money.of("100.00"), Money.of("500.00")));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccountId":"%s","toAccountId":"%s","amount":500.00}
                                """.formatted(ALICE, BOB)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_BALANCE"));
    }

    @Test
    void same_account_transfer_returns_400() throws Exception {
        when(transferUseCase.transfer(any(), any(), any()))
                .thenThrow(new SameAccountTransferException());

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccountId":"%s","toAccountId":"%s","amount":10.00}
                                """.formatted(ALICE, ALICE)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SAME_ACCOUNT"));
    }

    @Test
    void account_not_found_returns_404() throws Exception {
        when(transferUseCase.transfer(any(), any(), any()))
                .thenThrow(new AccountNotFoundException(java.util.UUID.fromString(ALICE)));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccountId":"%s","toAccountId":"%s","amount":10.00}
                                """.formatted(ALICE, BOB)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));
    }

    @Test
    void concurrency_conflict_returns_409() throws Exception {
        when(transferUseCase.transfer(any(), any(), any()))
                .thenThrow(new OptimisticLockingFailureException("race"));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccountId":"%s","toAccountId":"%s","amount":10.00}
                                """.formatted(ALICE, BOB)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONCURRENCY_CONFLICT"));
    }

    @Test
    void invalid_body_missing_amount_returns_400() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccountId":"%s","toAccountId":"%s"}
                                """.formatted(ALICE, BOB)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformed_json_returns_400() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"));
    }

    @Test
    void get_account_returns_200() throws Exception {
        when(accountRepository.findById(java.util.UUID.fromString(ALICE)))
                .thenReturn(Optional.of(new com.wallet.domain.model.Account(
                        java.util.UUID.fromString(ALICE), "Alice", Money.of("1000.00"))));

        mockMvc.perform(get("/accounts/" + ALICE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value("Alice"))
                .andExpect(jsonPath("$.balance").value(1000.00));
    }
}
