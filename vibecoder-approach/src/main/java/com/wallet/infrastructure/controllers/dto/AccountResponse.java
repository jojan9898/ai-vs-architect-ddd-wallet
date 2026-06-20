package com.wallet.infrastructure.controllers.dto;

import com.wallet.domain.model.Account;
import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String owner,
        BigDecimal balance
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getOwner(),
                account.getBalance().amount()
        );
    }
}
