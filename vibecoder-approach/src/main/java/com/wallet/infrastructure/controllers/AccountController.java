package com.wallet.infrastructure.controllers;

import com.wallet.domain.exception.AccountNotFoundException;
import com.wallet.domain.model.Account;
import com.wallet.domain.repository.AccountRepository;
import com.wallet.infrastructure.controllers.dto.AccountResponse;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountRepository repo;

    public AccountController(AccountRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID id) {
        Account account = repo.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return ResponseEntity.ok(AccountResponse.from(account));
    }
}
