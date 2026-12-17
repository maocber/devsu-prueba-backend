package com.banco.clientes.dto;

public record ClienteEventoDTO(
        String tipoEvento,
        String clienteId,
        String nombre,
        Boolean estado
) {}