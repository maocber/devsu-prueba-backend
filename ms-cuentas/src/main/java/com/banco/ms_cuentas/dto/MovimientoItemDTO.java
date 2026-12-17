package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoItemDTO(
        LocalDate fecha,
        String cliente,
        String numeroCuenta,
        String tipo,
        BigDecimal saldoInicial,
        Boolean estado,
        BigDecimal movimiento,
        BigDecimal saldoDisponible
) {}