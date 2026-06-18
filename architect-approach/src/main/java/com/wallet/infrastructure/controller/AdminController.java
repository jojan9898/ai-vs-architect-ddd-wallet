package com.wallet.infrastructure.controller;

import com.wallet.application.InicializarExperimentoUseCase;
import com.wallet.domain.Dinero;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final InicializarExperimentoUseCase inicializarUseCase;

    public AdminController(InicializarExperimentoUseCase inicializarUseCase) {
        this.inicializarUseCase = inicializarUseCase;
    }

    @PostMapping("/seed")
    public ResponseEntity<SeedResponse> seed() {
        InicializarExperimentoUseCase.Resultado r = inicializarUseCase.ejecutar();
        return ResponseEntity.ok(new SeedResponse(r.cuentaId(), r.saldoInicial().monto()));
    }

    public record SeedResponse(Long cuentaId, BigDecimal saldoInicial) {
    }
}
