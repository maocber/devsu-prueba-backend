package com.banco.clientes.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_CLIENTE_CUENTAS = "cuentas.cliente.queue";

    @Value("${app.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.routing-key-cliente}")
    private String routingKeyCliente;

    @Bean
    public DirectExchange bancoExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Queue cuentasClienteQueue() {
        return QueueBuilder.durable(QUEUE_CLIENTE_CUENTAS).build();
    }

    @Bean
    public Binding bindingClienteCuentas(Queue cuentasClienteQueue, DirectExchange bancoExchange) {
        return BindingBuilder.bind(cuentasClienteQueue).to(bancoExchange).with(routingKeyCliente);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}