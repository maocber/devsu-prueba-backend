package com.banco.ms_cuentas.dto;

import java.time.LocalDate;
import java.util.List;

public record ReporteTodasTransaccionesDTO(
        String clienteId,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        int totalCuentas,
        int totalTransacciones,
        List<TransaccionGlobalItemDTO> transacciones
) {}