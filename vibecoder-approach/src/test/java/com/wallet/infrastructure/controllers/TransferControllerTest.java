package com.wallet.infrastructure.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wallet.application.TransferUseCase;
import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.exception.InsufficientBalanceException;
import com.wallet.domain.exception.SameAccountTransferException;
import com.wallet.domain.model.Money;
import com.wallet.domain.model.TransferResult;
import com.wallet.infrastructure.controllers.dto.TransferRequest;
import com.wallet.infrastructure.exceptionhandler.GlobalExceptionHandler;
import com.wallet.infrastructure.seed.SeedData;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TransferController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("TransferController HTTP")
class TransferControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    TransferUseCase useCase;

    private static final String TRANSFER_JSON_TEMPLATE =
            """
            {
              "fromAccountId": "%s",
              "toAccountId": "%s",
              "amount": %s
            }
            """;

    @Test
    void returns_200_on_successful_transfer() throws Exception {
        UUID from = SeedData.ACCOUNT_ALICE;
        UUID to = SeedData.ACCOUNT_BOB;
        when(useCase.transfer(any(), any(), any()))
                .thenReturn(new TransferResult(from, to, Money.of("300.00"),
                        Money.of("700.00"), Money.of("1300.00")));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON_TEMPLATE.formatted(from, to, "300.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.amount").value(300.00))
                .andExpect(jsonPath("$.fromBalance").value(700.00))
                .andExpect(jsonPath("$.toBalance").value(1300.00));
    }

    @Test
    void returns_400_on_insufficient_balance() throws Exception {
        UUID from = SeedData.ACCOUNT_ALICE;
        UUID to = SeedData.ACCOUNT_BOB;
        when(useCase.transfer(any(), any(), any()))
                .thenThrow(new InsufficientBalanceException(from, Money.of("100.00"), Money.of("500.00")));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON_TEMPLATE.formatted(from, to, "500.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_BALANCE"));
    }

    @Test
    void returns_404_on_account_not_found() throws Exception {
        UUID from = SeedData.ACCOUNT_ALICE;
        UUID to = SeedData.ACCOUNT_BOB;
        when(useCase.transfer(any(), any(), any()))
                .thenThrow(new AccountNotFoundException(from));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON_TEMPLATE.formatted(from, to, "100.00")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));
    }

    @Test
    void returns_400_on_same_account_transfer() throws Exception {
        UUID from = SeedData.ACCOUNT_ALICE;
        when(useCase.transfer(any(), any(), any()))
                .thenThrow(new SameAccountTransferException());

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON_TEMPLATE.formatted(from, from, "100.00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("SAME_ACCOUNT"));
    }

    @Test
    void returns_400_on_invalid_request_missing_fields() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void returns_400_on_non_positive_amount() throws Exception {
        UUID from = SeedData.ACCOUNT_ALICE;
        UUID to = SeedData.ACCOUNT_BOB;
        when(useCase.transfer(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("transfer amount must be positive"));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TRANSFER_JSON_TEMPLATE.formatted(from, to, "-50.00")))
                .andExpect(status().isBadRequest());
    }
}
