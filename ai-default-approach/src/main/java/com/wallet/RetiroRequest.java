package com.wallet;

import jakarta.validation.constraints.Positive;

public record RetiroRequest(@Positive Double monto) {
}
