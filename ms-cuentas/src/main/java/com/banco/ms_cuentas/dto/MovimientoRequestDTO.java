package com.banco.ms_cuentas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoRequestDTO(
        @NotBlank String numeroCuenta,
        LocalDate fecha,
        @NotBlank String tipoMovimiento,
        @NotNull BigDecimal valor
) {}