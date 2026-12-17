package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransaccionCuentaDTO(
        Long id,
        LocalDate fecha,
        String tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldoResultante
) {}