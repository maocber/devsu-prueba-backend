package com.banco.ms_cuentas.service;

import com.banco.ms_cuentas.dto.MovimientoItemDTO;
import com.banco.ms_cuentas.dto.ReporteEstadoCuentaDTO;
import com.banco.ms_cuentas.dto.ReporteTodasTransaccionesDTO;
import com.banco.ms_cuentas.dto.ReporteTransaccionesCuentaDTO;
import com.banco.ms_cuentas.dto.TransaccionCuentaDTO;
import com.banco.ms_cuentas.dto.TransaccionGlobalItemDTO;
import com.banco.ms_cuentas.entity.ClienteRef;
import com.banco.ms_cuentas.entity.Cuenta;
import com.banco.ms_cuentas.entity.Movimiento;
import com.banco.ms_cuentas.exception.RecursoNoEncontradoException;
import com.banco.ms_cuentas.repository.ClienteRefRepository;
import com.banco.ms_cuentas.repository.CuentaRepository;
import com.banco.ms_cuentas.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ClienteRefRepository clienteRefRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    @Transactional(readOnly = true)
    public ReporteEstadoCuentaDTO generarEstadoCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        log.info("Generando reporte estado de cuenta para clienteId={} entre {} y {}",
                clienteId, fechaInicio, fechaFin);

        ClienteRef cliente = clienteRefRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + clienteId));

        List<Cuenta> cuentas = cuentaRepository.findByClienteId(clienteId);
        List<ReporteEstadoCuentaDTO.CuentaResumen> resumenCuentas = cuentas.stream()
                .map(c -> new ReporteEstadoCuentaDTO.CuentaResumen(
                        c.getNumeroCuenta(), c.getTipoCuenta(),
                        c.getSaldoInicial(), c.getSaldoDisponible(), c.getEstado()))
                .toList();

        List<MovimientoItemDTO> items = new ArrayList<>();
        for (Cuenta cuenta : cuentas) {
            List<Movimiento> movs = movimientoRepository
                    .findByCuentaIdAndFechaBetweenOrderByFechaDescIdDesc(cuenta.getId(), fechaInicio, fechaFin);
            for (Movimiento m : movs) {
                items.add(new MovimientoItemDTO(
                        m.getFecha(),
                        cliente.getNombre(),
                        cuenta.getNumeroCuenta(),
                        cuenta.getTipoCuenta(),
                        cuenta.getSaldoInicial(),
                        cuenta.getEstado(),
                        m.getValor(),
                        m.getSaldo()
                ));
            }
        }

        return new ReporteEstadoCuentaDTO(
                cliente.getClienteId(),
                cliente.getNombre(),
                fechaInicio,
                fechaFin,
                resumenCuentas,
                items
        );
    }

    @Transactional(readOnly = true)
    public ReporteTransaccionesCuentaDTO obtenerTransaccionesPorCuenta(
            String numeroCuenta, LocalDate fechaInicio, LocalDate fechaFin) {
        log.info("Consultando transacciones para numeroCuenta={}, fechaInicio={}, fechaFin={}",
                numeroCuenta, fechaInicio, fechaFin);

        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada: " + numeroCuenta));

        LocalDate desde = fechaInicio != null ? fechaInicio : LocalDate.MIN;
        LocalDate hasta = fechaFin != null ? fechaFin : LocalDate.MAX;

        List<Movimiento> movimientos = (fechaInicio != null || fechaFin != null)
                ? movimientoRepository.findByCuentaIdAndFechaBetweenOrderByFechaDescIdDesc(cuenta.getId(), desde, hasta)
                : movimientoRepository.findByCuentaIdOrderByFechaDescIdDesc(cuenta.getId());

        List<TransaccionCuentaDTO> transacciones = movimientos.stream()
                .map(m -> new TransaccionCuentaDTO(
                        m.getId(),
                        m.getFecha(),
                        m.getTipoMovimiento(),
                        m.getValor(),
                        m.getSaldo()
                ))
                .toList();

        return new ReporteTransaccionesCuentaDTO(
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getClienteId(),
                cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(),
                cuenta.getEstado(),
                fechaInicio,
                fechaFin,
                transacciones.size(),
                transacciones
        );
    }

    @Transactional(readOnly = true)
    public ReporteTodasTransaccionesDTO obtenerTodasLasTransacciones(
            String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        log.info("Consultando transacciones globales - clienteId={}, fechaInicio={}, fechaFin={}",
                clienteId, fechaInicio, fechaFin);

        List<Cuenta> cuentasBase = (clienteId != null && !clienteId.isBlank())
                ? cuentaRepository.findByClienteId(clienteId.trim())
                : cuentaRepository.findAll();

        Map<Long, Cuenta> cuentasPorId = cuentasBase.stream()
                .collect(Collectors.toMap(Cuenta::getId, c -> c));

        Map<String, String> nombresPorCliente = clienteRefRepository.findAll().stream()
                .collect(Collectors.toMap(ClienteRef::getClienteId, ClienteRef::getNombre, (a, b) -> a));

        LocalDate desde = fechaInicio != null ? fechaInicio : LocalDate.MIN;
        LocalDate hasta = fechaFin != null ? fechaFin : LocalDate.MAX;

        List<Movimiento> movimientosCrudos = (fechaInicio != null || fechaFin != null)
                ? movimientoRepository.findByFechaBetweenOrderByFechaDescIdDesc(desde, hasta)
                : movimientoRepository.findAllByOrderByFechaDescIdDesc();

        Set<Long> cuentasConMovimientos = new HashSet<>();
        List<TransaccionGlobalItemDTO> items = new ArrayList<>();

        for (Movimiento m : movimientosCrudos) {
            Cuenta cuenta = cuentasPorId.get(m.getCuenta().getId());
            if (cuenta == null) {
                continue;
            }
            cuentasConMovimientos.add(cuenta.getId());
            String nombreCliente = nombresPorCliente.getOrDefault(cuenta.getClienteId(), cuenta.getClienteId());

            items.add(new TransaccionGlobalItemDTO(
                    m.getId(),
                    m.getFecha(),
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta(),
                    cuenta.getClienteId(),
                    nombreCliente,
                    m.getTipoMovimiento(),
                    m.getValor(),
                    m.getSaldo()
            ));
        }

        int totalCuentasReportadas = (clienteId != null && !clienteId.isBlank())
                ? cuentasBase.size()
                : cuentasConMovimientos.size();

        return new ReporteTodasTransaccionesDTO(
                (clienteId != null && !clienteId.isBlank()) ? clienteId.trim() : null,
                fechaInicio,
                fechaFin,
                totalCuentasReportadas,
                items.size(),
                items
        );
    }
}