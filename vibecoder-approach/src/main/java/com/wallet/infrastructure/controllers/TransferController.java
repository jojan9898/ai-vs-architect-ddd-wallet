package com.wallet.infrastructure.controllers;

import com.wallet.application.TransferUseCase;
import com.wallet.domain.model.Money;
import com.wallet.domain.model.TransferResult;
import com.wallet.infrastructure.controllers.dto.TransferRequest;
import com.wallet.infrastructure.controllers.dto.TransferResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferUseCase useCase;

    public TransferController(TransferUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        TransferResult result = useCase.transfer(
                request.fromAccountId(),
                request.toAccountId(),
                Money.of(request.amount())
        );
        return ResponseEntity.ok(TransferResponse.from(result));
    }
}
