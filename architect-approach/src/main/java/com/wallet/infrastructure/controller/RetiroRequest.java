package com.wallet.infrastructure.controller;

import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RetiroRequest(@Positive BigDecimal monto) {
}
