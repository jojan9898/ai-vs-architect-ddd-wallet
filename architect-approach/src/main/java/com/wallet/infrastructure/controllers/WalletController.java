package com.wallet.infrastructure.controllers;

import com.wallet.application.TransferUseCase;
import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.model.Account;
import com.wallet.domain.repository.AccountRepository;
import com.wallet.infrastructure.controllers.dto.AccountResponse;
import com.wallet.infrastructure.controllers.dto.TransferRequest;
import com.wallet.infrastructure.controllers.dto.TransferResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Thin HTTP shell. Parses the request, delegates to the use case, maps the result.
 * Zero business rules live here.
 */
@RestController
@RequestMapping
public class WalletController {

    private final TransferUseCase transferUseCase;
    private final AccountRepository accountRepository;

    public WalletController(TransferUseCase transferUseCase, AccountRepository accountRepository) {
        this.transferUseCase = transferUseCase;
        this.accountRepository = accountRepository;
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        TransferUseCase.TransferResult result = transferUseCase.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount());
        return ResponseEntity.ok(TransferResponse.from(result));
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return ResponseEntity.ok(AccountResponse.from(account));
    }
}
