package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteTransaccionesCuentaDTO(
        String numeroCuenta,
        String tipoCuenta,
        String clienteId,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        int totalTransacciones,
        List<TransaccionCuentaDTO> transacciones
) {}