package com.banco.ms_cuentas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteEstadoCuentaDTO(
        String clienteId,
        String clienteNombre,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<CuentaResumen> cuentas,
        List<MovimientoItemDTO> movimientos
) {
    public record CuentaResumen(
            String numeroCuenta,
            String tipoCuenta,
            BigDecimal saldoInicial,
            BigDecimal saldoDisponible,
            Boolean estado
    ) {}
}