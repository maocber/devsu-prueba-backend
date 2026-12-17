package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;

public record CuentaResponseDTO(
        Long id,
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        String clienteId
) {}