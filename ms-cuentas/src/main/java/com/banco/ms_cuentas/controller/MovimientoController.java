package com.banco.ms_cuentas.controller;

import com.banco.ms_cuentas.dto.MovimientoRequestDTO;
import com.banco.ms_cuentas.dto.MovimientoResponseDTO;
import com.banco.ms_cuentas.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    @PostMapping
    public ResponseEntity<MovimientoResponseDTO> registrar(@Valid @RequestBody MovimientoRequestDTO request) {
        log.info("POST /movimientos - cuenta={}", request.numeroCuenta());
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponseDTO>> listar() {
        log.info("GET /movimientos");
        return ResponseEntity.ok(movimientoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> obtenerPorId(@PathVariable Long id) {
        log.info("GET /movimientos/{}", id);
        return ResponseEntity.ok(movimientoService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> actualizar(@PathVariable Long id,
                                                            @Valid @RequestBody MovimientoRequestDTO request) {
        log.info("PUT /movimientos/{}", id);
        return ResponseEntity.ok(movimientoService.actualizar(id, request));
    }
}