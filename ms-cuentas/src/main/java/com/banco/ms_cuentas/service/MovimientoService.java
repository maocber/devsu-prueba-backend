package com.banco.ms_cuentas.service;

import com.banco.ms_cuentas.dto.MovimientoRequestDTO;
import com.banco.ms_cuentas.dto.MovimientoResponseDTO;
import com.banco.ms_cuentas.entity.Cuenta;
import com.banco.ms_cuentas.entity.Movimiento;
import com.banco.ms_cuentas.exception.RecursoNoEncontradoException;
import com.banco.ms_cuentas.exception.SaldoNoDisponibleException;
import com.banco.ms_cuentas.repository.CuentaRepository;
import com.banco.ms_cuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    @Transactional
    public MovimientoResponseDTO registrar(MovimientoRequestDTO dto) {
        log.info("Registrando movimiento en cuenta={} tipo={} valor={}",
                dto.numeroCuenta(), dto.tipoMovimiento(), dto.valor());

        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(dto.numeroCuenta())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cuenta no encontrada: " + dto.numeroCuenta()));

        BigDecimal delta = normalizarValor(dto.tipoMovimiento(), dto.valor());
        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(delta);

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento mov = new Movimiento();
        mov.setFecha(dto.fecha() != null ? dto.fecha() : LocalDate.now());
        mov.setTipoMovimiento(dto.tipoMovimiento());
        mov.setValor(delta);
        mov.setSaldo(nuevoSaldo);
        mov.setCuenta(cuenta);

        Movimiento guardado = movimientoRepository.save(mov);
        log.info("Movimiento registrado: id={}, cuenta={}, nuevoSaldo={}",
                guardado.getId(), cuenta.getNumeroCuenta(), nuevoSaldo);

        return new MovimientoResponseDTO(
                guardado.getId(),
                cuenta.getNumeroCuenta(),
                guardado.getFecha(),
                guardado.getTipoMovimiento(),
                guardado.getValor(),
                guardado.getSaldo()
        );
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> listar() {
        return movimientoRepository.findAll().stream()
                .map(m -> new MovimientoResponseDTO(
                        m.getId(), m.getCuenta().getNumeroCuenta(), m.getFecha(),
                        m.getTipoMovimiento(), m.getValor(), m.getSaldo()))
                .toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponseDTO obtenerPorId(Long id) {
        Movimiento m = movimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento no encontrado con id: " + id));
        return new MovimientoResponseDTO(
                m.getId(), m.getCuenta().getNumeroCuenta(), m.getFecha(),
                m.getTipoMovimiento(), m.getValor(), m.getSaldo());
    }

    @Transactional
    public MovimientoResponseDTO actualizar(Long id, MovimientoRequestDTO dto) {
        Movimiento m = movimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento no encontrado con id: " + id));
        if (dto.fecha() != null) {
            m.setFecha(dto.fecha());
        }
        m.setTipoMovimiento(dto.tipoMovimiento());
        Movimiento actualizado = movimientoRepository.save(m);
        return new MovimientoResponseDTO(
                actualizado.getId(), actualizado.getCuenta().getNumeroCuenta(), actualizado.getFecha(),
                actualizado.getTipoMovimiento(), actualizado.getValor(), actualizado.getSaldo());
    }

    private BigDecimal normalizarValor(String tipoMovimiento, BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("El valor del movimiento debe ser distinto de cero");
        }
        String tipo = tipoMovimiento.trim().toLowerCase();
        if ((tipo.contains("retiro") || tipo.contains("debito") || tipo.contains("débito"))
                && valor.compareTo(BigDecimal.ZERO) > 0) {
            return valor.negate();
        }
        return valor;
    }
}