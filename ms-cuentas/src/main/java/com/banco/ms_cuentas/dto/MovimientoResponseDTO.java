package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoResponseDTO(
        Long id,
        String numeroCuenta,
        LocalDate fecha,
        String tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldo
) {}