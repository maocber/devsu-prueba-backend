package com.banco.ms_cuentas.controller;

import com.banco.ms_cuentas.dto.ReporteEstadoCuentaDTO;
import com.banco.ms_cuentas.dto.ReporteTodasTransaccionesDTO;
import com.banco.ms_cuentas.dto.ReporteTransaccionesCuentaDTO;
import com.banco.ms_cuentas.service.ReporteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    public ResponseEntity<ReporteEstadoCuentaDTO> obtenerReporte(
            @RequestParam String clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        log.info("GET /reportes - clienteId={}, desde={}, hasta={}", clienteId, fechaInicio, fechaFin);
        return ResponseEntity.ok(reporteService.generarEstadoCuenta(clienteId, fechaInicio, fechaFin));
    }

    @GetMapping("/cuentas/{numeroCuenta}/transacciones")
    public ResponseEntity<ReporteTransaccionesCuentaDTO> obtenerTransaccionesPorCuenta(
            @PathVariable String numeroCuenta,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        log.info("GET /reportes/cuentas/{}/transacciones - desde={}, hasta={}",
                numeroCuenta, fechaInicio, fechaFin);
        return ResponseEntity.ok(
                reporteService.obtenerTransaccionesPorCuenta(numeroCuenta, fechaInicio, fechaFin));
    }

    @GetMapping("/transacciones")
    public ResponseEntity<ReporteTodasTransaccionesDTO> obtenerTodasLasTransacciones(
            @RequestParam(required = false) String clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        log.info("GET /reportes/transacciones - clienteId={}, desde={}, hasta={}",
                clienteId, fechaInicio, fechaFin);
        return ResponseEntity.ok(
                reporteService.obtenerTodasLasTransacciones(clienteId, fechaInicio, fechaFin));
    }
}