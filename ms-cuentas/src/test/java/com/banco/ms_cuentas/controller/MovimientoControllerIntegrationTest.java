package com.banco.ms_cuentas.controller;

import com.banco.ms_cuentas.dto.MovimientoRequestDTO;
import com.banco.ms_cuentas.dto.MovimientoResponseDTO;
import com.banco.ms_cuentas.exception.SaldoNoDisponibleException;
import com.banco.ms_cuentas.service.MovimientoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovimientoController.class)
class MovimientoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimientoService movimientoService;

    @Test
    void debeRetornar201AlRegistrarMovimientoValido() throws Exception {
        MovimientoResponseDTO response = new MovimientoResponseDTO(
                1L, "478758", LocalDate.of(2026, 12, 16),
                "Retiro", new BigDecimal("-575"), new BigDecimal("1425")
        );
        when(movimientoService.registrar(any(MovimientoRequestDTO.class))).thenReturn(response);

        String jsonBody = """
                {
                  "numeroCuenta": "478758",
                  "fecha": "2026-12-16",
                  "tipoMovimiento": "Retiro",
                  "valor": 575
                }
                """;

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.saldo").value(1425));
    }

    @Test
    void debeRetornar400ConMensajeSaldoNoDisponible() throws Exception {
        when(movimientoService.registrar(any(MovimientoRequestDTO.class)))
                .thenThrow(new SaldoNoDisponibleException());

        String jsonBody = """
                {
                  "numeroCuenta": "478758",
                  "fecha": "2026-12-16",
                  "tipoMovimiento": "Retiro",
                  "valor": 99999
                }
                """;

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }
}