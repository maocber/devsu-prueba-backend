package com.banco.ms_cuentas.service;

import com.banco.ms_cuentas.dto.MovimientoRequestDTO;
import com.banco.ms_cuentas.dto.MovimientoResponseDTO;
import com.banco.ms_cuentas.entity.Cuenta;
import com.banco.ms_cuentas.entity.Movimiento;
import com.banco.ms_cuentas.exception.SaldoNoDisponibleException;
import com.banco.ms_cuentas.repository.CuentaRepository;
import com.banco.ms_cuentas.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private MovimientoService movimientoService;

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta("Ahorros");
        cuenta.setSaldoInicial(new BigDecimal("2000"));
        cuenta.setSaldoDisponible(new BigDecimal("2000"));
        cuenta.setEstado(true);
        cuenta.setClienteId("CLI-001");
    }

    @Test
    void debeRegistrarRetiroYActualizarSaldoDisponible() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(inv -> {
            Movimiento m = inv.getArgument(0);
            m.setId(10L);
            return m;
        });

        MovimientoRequestDTO req = new MovimientoRequestDTO(
                "478758", LocalDate.of(2026, 12, 16), "Retiro", new BigDecimal("575")
        );

        MovimientoResponseDTO res = movimientoService.registrar(req);

        assertEquals(new BigDecimal("-575"), res.valor());
        assertEquals(new BigDecimal("1425"), res.saldo());
        assertEquals(new BigDecimal("1425"), cuenta.getSaldoDisponible());
        verify(movimientoRepository, times(1)).save(any(Movimiento.class));
    }

    @Test
    void debeLanzarSaldoNoDisponibleCuandoExcedeSaldo() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));

        MovimientoRequestDTO req = new MovimientoRequestDTO(
                "478758", LocalDate.of(2026, 12, 16), "Retiro", new BigDecimal("99999")
        );

        SaldoNoDisponibleException ex = assertThrows(
                SaldoNoDisponibleException.class,
                () -> movimientoService.registrar(req)
        );

        assertEquals("Saldo no disponible", ex.getMessage());
        assertEquals(new BigDecimal("2000"), cuenta.getSaldoDisponible());
        verify(movimientoRepository, never()).save(any());
    }
}