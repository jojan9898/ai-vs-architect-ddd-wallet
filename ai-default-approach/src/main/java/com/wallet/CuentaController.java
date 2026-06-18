package com.wallet;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @PostMapping("/{id}/retiro")
    public ResponseEntity<Void> retirar(@PathVariable Long id, @Valid @RequestBody RetiroRequest request) {
        cuentaService.retirar(id, request.monto());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaldoResponse> saldo(@PathVariable Long id) {
        return ResponseEntity.ok(new SaldoResponse(id, cuentaService.saldo(id)));
    }

    public record SaldoResponse(Long id, Double saldo) {
    }
}
