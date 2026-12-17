package com.banco.clientes.dto;

import jakarta.validation.constraints.*;

public record ClienteRequestDTO(
        String clienteId,
        @NotBlank String nombre,
        String genero,
        @NotNull @Min(0) Integer edad,
        @NotBlank String identificacion,
        @NotBlank String direccion,
        @NotBlank String telefono,
        @NotBlank String contrasena,
        Boolean estado
) {}