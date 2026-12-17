package com.banco.ms_cuentas.controller;

import com.banco.ms_cuentas.dto.CuentaRequestDTO;
import com.banco.ms_cuentas.dto.CuentaResponseDTO;
import com.banco.ms_cuentas.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> crear(@Valid @RequestBody CuentaRequestDTO request) {
        log.info("POST /cuentas - numeroCuenta={}", request.numeroCuenta());
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<CuentaResponseDTO>> listar() {
        log.info("GET /cuentas");
        return ResponseEntity.ok(cuentaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /cuentas/{}", id);
        return ResponseEntity.ok(cuentaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> actualizar(@PathVariable Long id,
                                                        @Valid @RequestBody CuentaRequestDTO request) {
        log.info("PUT /cuentas/{}", id);
        return ResponseEntity.ok(cuentaService.actualizar(id, request));
    }
}