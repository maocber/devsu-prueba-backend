package com.banco.ms_cuentas.messaging;

import com.banco.ms_cuentas.dto.ClienteEventoDTO;
import com.banco.ms_cuentas.entity.ClienteRef;
import com.banco.ms_cuentas.repository.ClienteRefRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventListener {

    private final ClienteRefRepository clienteRefRepository;

    @RabbitListener(queues = "${app.rabbitmq.queue-cliente}")
    @Transactional
    public void recibirEventoCliente(ClienteEventoDTO evento) {
        log.info("Evento recibido en ms-cuentas: tipo={}, clienteId={}, nombre={}",
                evento.tipoEvento(), evento.clienteId(), evento.nombre());

        ClienteRef ref = clienteRefRepository.findById(evento.clienteId())
                .orElseGet(ClienteRef::new);
        ref.setClienteId(evento.clienteId());
        ref.setNombre(evento.nombre());
        ref.setEstado(evento.estado() != null ? evento.estado() : true);

        clienteRefRepository.save(ref);
        log.info("Referencia local actualizada para clienteId={}", evento.clienteId());
    }
}
