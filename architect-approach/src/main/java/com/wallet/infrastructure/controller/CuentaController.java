package com.wallet.infrastructure.controller;

import com.wallet.application.RetirarUseCase;
import com.wallet.domain.CuentaBancaria;
import com.wallet.domain.CuentaNoEncontradaException;
import com.wallet.domain.CuentaRepository;
import com.wallet.domain.Dinero;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {

    private final RetirarUseCase retirarUseCase;
    private final CuentaRepository cuentaRepository;

    public CuentaController(RetirarUseCase retirarUseCase, CuentaRepository cuentaRepository) {
        this.retirarUseCase = retirarUseCase;
        this.cuentaRepository = cuentaRepository;
    }

    @PostMapping("/{id}/retiro")
    public ResponseEntity<Void> retirar(@PathVariable Long id, @Valid @RequestBody RetiroRequest request) {
        retirarUseCase.ejecutar(id, Dinero.of(request.monto()));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaldoResponse> saldo(@PathVariable Long id) {
        CuentaBancaria cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
        return ResponseEntity.ok(new SaldoResponse(id, cuenta.getSaldo().monto()));
    }

    public record SaldoResponse(Long id, BigDecimal saldo) {
    }
}
