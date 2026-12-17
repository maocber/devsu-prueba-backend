package com.banco.ms_cuentas.dto;

public record ClienteEventoDTO(
        String tipoEvento,
        String clienteId,
        String nombre,
        Boolean estado
) {}
