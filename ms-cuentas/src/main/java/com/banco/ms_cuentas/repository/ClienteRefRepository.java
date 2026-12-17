package com.banco.ms_cuentas.repository;

import com.banco.ms_cuentas.entity.ClienteRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRefRepository extends JpaRepository<ClienteRef, String> {
}