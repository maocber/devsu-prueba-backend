package com.banco.ms_cuentas.repository;

import com.banco.ms_cuentas.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByCuentaIdAndFechaBetweenOrderByFechaDescIdDesc(
            Long cuentaId, LocalDate fechaInicio, LocalDate fechaFin
    );

    List<Movimiento> findByCuentaIdOrderByFechaDescIdDesc(Long cuentaId);

    List<Movimiento> findAllByOrderByFechaDescIdDesc();

    List<Movimiento> findByFechaBetweenOrderByFechaDescIdDesc(LocalDate fechaInicio, LocalDate fechaFin);
}