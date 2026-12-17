package com.banco.ms_cuentas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cliente_ref")
public class ClienteRef {

    @Id
    @Column(name = "cliente_id", length = 60, nullable = false)
    private String clienteId;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false)
    private Boolean estado;
}