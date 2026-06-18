package com.wallet;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final CuentaService cuentaService;

    public AdminController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @PostMapping("/seed")
    public ResponseEntity<SeedResponse> seed() {
        cuentaService.inicializarExperimento();
        return ResponseEntity.ok(new SeedResponse(1L, 1000.0));
    }

    public record SeedResponse(Long cuentaId, Double saldoInicial) {
    }
}
