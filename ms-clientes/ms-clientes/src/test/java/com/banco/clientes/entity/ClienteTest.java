package com.banco.clientes.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    @Test
    void debeHeredarPropiedadesDePersonaYAsignarDatosDeCliente() {
        Cliente cliente = new Cliente();
        cliente.setClienteId("CLI-001");
        cliente.setNombre("Jose Lema");
        cliente.setGenero("M");
        cliente.setEdad(35);
        cliente.setIdentificacion("1712345678");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("098254785");
        cliente.setContrasena("1234");
        cliente.setEstado(true);

        assertInstanceOf(Persona.class, cliente);
        assertEquals("CLI-001", cliente.getClienteId());
        assertEquals("Jose Lema", cliente.getNombre());
        assertEquals("Otavalo sn y principal", cliente.getDireccion());
        assertTrue(cliente.getEstado());
    }
}