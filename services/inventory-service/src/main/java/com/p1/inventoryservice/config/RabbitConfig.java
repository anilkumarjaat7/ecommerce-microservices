package com.p1.inventoryservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String STOCK_COMMAND_QUEUE = "inventory.stock.command";
    public static final String STOCK_COMMAND_DLQ = "inventory.stock.command.dlq";
    private static final String DEAD_LETTER_EXCHANGE = "inventory.dlx";

    @Bean
    Queue stockCommandQueue() {
        return QueueBuilder.durable(STOCK_COMMAND_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(STOCK_COMMAND_DLQ)
                .build();
    }

    @Bean
    DirectExchange inventoryDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue stockCommandDeadLetterQueue() {
        return QueueBuilder.durable(STOCK_COMMAND_DLQ).build();
    }

    @Bean
    Binding stockCommandDeadLetterBinding() {
        return BindingBuilder.bind(stockCommandDeadLetterQueue())
                .to(inventoryDeadLetterExchange())
                .with(STOCK_COMMAND_DLQ);
    }
}
