package com.banco.clientes.messaging;

import com.banco.clientes.dto.ClienteEventoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.routing-key-cliente}")
    private String routingKeyCliente;

    public void publicarEvento(ClienteEventoDTO evento) {
        log.info("Publicando evento {} para clienteId={}", evento.tipoEvento(), evento.clienteId());
        rabbitTemplate.convertAndSend(exchangeName, routingKeyCliente, evento);
    }
}
