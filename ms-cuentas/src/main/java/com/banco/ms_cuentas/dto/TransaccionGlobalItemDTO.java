package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransaccionGlobalItemDTO(
        Long movimientoId,
        LocalDate fecha,
        String numeroCuenta,
        String tipoCuenta,
        String clienteId,
        String clienteNombre,
        String tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldoResultante
) {}