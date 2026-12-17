package com.banco.clientes.service;

import com.banco.clientes.dto.ClienteEventoDTO;
import com.banco.clientes.dto.ClienteRequestDTO;
import com.banco.clientes.dto.ClienteResponseDTO;
import com.banco.clientes.entity.Cliente;
import com.banco.clientes.exception.RecursoNoEncontradoException;
import com.banco.clientes.messaging.ClienteEventPublisher;
import com.banco.clientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ClienteResponseDTO crear(ClienteRequestDTO dto) {
        log.info("Iniciando creación de cliente con identificación={}", dto.identificacion());

        if (clienteRepository.existsByIdentificacion(dto.identificacion())) {
            log.warn("Intento de crear cliente duplicado con identificación={}", dto.identificacion());
            throw new IllegalArgumentException("Ya existe un cliente con la identificación " + dto.identificacion());
        }

        Cliente cliente = new Cliente();
        String codigoCliente = (dto.clienteId() != null && !dto.clienteId().isBlank())
                ? dto.clienteId()
                : "CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        cliente.setClienteId(codigoCliente);
        mapearDatos(cliente, dto);
        cliente.setEstado(dto.estado() != null ? dto.estado() : true);

        Cliente guardado = clienteRepository.save(cliente);
        log.info("Cliente creado exitosamente: id={}, clienteId={}, estado={}",
                guardado.getId(), guardado.getClienteId(), guardado.getEstado());

        eventPublisher.publicarEvento(new ClienteEventoDTO(
                "CLIENTE_CREADO", guardado.getClienteId(), guardado.getNombre(), guardado.getEstado()
        ));
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos() {
        log.info("Consultando listado completo de clientes");
        List<ClienteResponseDTO> lista = clienteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
        log.info("Listado de clientes obtenido: total={}", lista.size());
        return lista;
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        log.info("Buscando cliente por id={}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cliente no encontrado al consultar por id={}", id);
                    return new RecursoNoEncontradoException("Cliente no encontrado con id: " + id);
                });
        log.info("Cliente encontrado: id={}, clienteId={}", cliente.getId(), cliente.getClienteId());
        return toResponse(cliente);
    }

    @Transactional
    public ClienteResponseDTO actualizar(Long id, ClienteRequestDTO dto) {
        log.info("Iniciando actualización de cliente con id={}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cliente no encontrado al intentar actualizar id={}", id);
                    return new RecursoNoEncontradoException("Cliente no encontrado con id: " + id);
                });

        if (dto.clienteId() != null && !dto.clienteId().isBlank()) {
            cliente.setClienteId(dto.clienteId());
        }
        mapearDatos(cliente, dto);
        if (dto.estado() != null) {
            cliente.setEstado(dto.estado());
        }

        Cliente actualizado = clienteRepository.save(cliente);
        log.info("Cliente actualizado exitosamente: id={}, clienteId={}, estado={}",
                actualizado.getId(), actualizado.getClienteId(), actualizado.getEstado());

        eventPublisher.publicarEvento(new ClienteEventoDTO(
                "CLIENTE_ACTUALIZADO", actualizado.getClienteId(), actualizado.getNombre(), actualizado.getEstado()
        ));
        return toResponse(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        log.info("Iniciando eliminación de cliente con id={}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cliente no encontrado al intentar eliminar id={}", id);
                    return new RecursoNoEncontradoException("Cliente no encontrado con id: " + id);
                });
        clienteRepository.delete(cliente);
        log.info("Cliente eliminado exitosamente: id={}, clienteId={}", id, cliente.getClienteId());
    }

    private void mapearDatos(Cliente cliente, ClienteRequestDTO dto) {
        cliente.setNombre(dto.nombre());
        cliente.setGenero(dto.genero());
        cliente.setEdad(dto.edad());
        cliente.setIdentificacion(dto.identificacion());
        cliente.setDireccion(dto.direccion());
        cliente.setTelefono(dto.telefono());
        cliente.setContrasena(passwordEncoder.encode(dto.contrasena()));
    }

    private ClienteResponseDTO toResponse(Cliente c) {
        return new ClienteResponseDTO(
                c.getId(), c.getClienteId(), c.getNombre(), c.getGenero(),
                c.getEdad(), c.getIdentificacion(), c.getDireccion(), c.getTelefono(), c.getEstado()
        );
    }
}