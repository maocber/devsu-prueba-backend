package com.banco.ms_cuentas.service;

import com.banco.ms_cuentas.dto.CuentaRequestDTO;
import com.banco.ms_cuentas.dto.CuentaResponseDTO;
import com.banco.ms_cuentas.entity.ClienteRef;
import com.banco.ms_cuentas.entity.Cuenta;
import com.banco.ms_cuentas.exception.RecursoNoEncontradoException;
import com.banco.ms_cuentas.repository.ClienteRefRepository;
import com.banco.ms_cuentas.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteRefRepository clienteRefRepository;

    @Transactional
    public CuentaResponseDTO crear(CuentaRequestDTO dto) {
        log.info("Creando cuenta {} para clienteId={}", dto.numeroCuenta(), dto.clienteId());
        if (cuentaRepository.existsByNumeroCuenta(dto.numeroCuenta())) {
            throw new IllegalArgumentException("Ya existe la cuenta " + dto.numeroCuenta());
        }
        ClienteRef clienteRef = clienteRefRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cliente no sincronizado en cuentas con clienteId: " + dto.clienteId()));

        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(dto.numeroCuenta());
        cuenta.setTipoCuenta(dto.tipoCuenta());
        cuenta.setSaldoInicial(dto.saldoInicial());
        cuenta.setSaldoDisponible(dto.saldoInicial());
        cuenta.setEstado(dto.estado() != null ? dto.estado() : true);
        cuenta.setClienteId(clienteRef.getClienteId());

        Cuenta guardada = cuentaRepository.save(cuenta);
        log.info("Cuenta creada: id={}, numeroCuenta={}, saldoDisponible={}",
                guardada.getId(), guardada.getNumeroCuenta(), guardada.getSaldoDisponible());
        return toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public List<CuentaResponseDTO> listar() {
        return cuentaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CuentaResponseDTO obtenerPorId(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada con id: " + id));
        return toResponse(cuenta);
    }

    @Transactional
    public CuentaResponseDTO actualizar(Long id, CuentaRequestDTO dto) {
        log.info("Actualizando cuenta con id={}", id);
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta no encontrada con id: " + id));

        cuenta.setTipoCuenta(dto.tipoCuenta());
        if (dto.estado() != null) {
            cuenta.setEstado(dto.estado());
        }
        Cuenta actualizada = cuentaRepository.save(cuenta);
        return toResponse(actualizada);
    }

    private CuentaResponseDTO toResponse(Cuenta c) {
        return new CuentaResponseDTO(
                c.getId(), c.getNumeroCuenta(), c.getTipoCuenta(),
                c.getSaldoInicial(), c.getSaldoDisponible(), c.getEstado(), c.getClienteId()
        );
    }
}