package com.banco.ms_cuentas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CuentaRequestDTO(
        @NotBlank String numeroCuenta,
        @NotBlank String tipoCuenta,
        @NotNull BigDecimal saldoInicial,
        Boolean estado,
        @NotBlank String clienteId
) {}