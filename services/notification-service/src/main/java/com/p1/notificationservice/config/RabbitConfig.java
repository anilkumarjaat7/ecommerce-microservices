package com.p1.notificationservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String ORDER_EXCHANGE = "ecommerce.orders";
    public static final String EMAIL_QUEUE = "notification.order.email";
    public static final String SMS_QUEUE = "notification.order.sms";

    private static final String DEAD_LETTER_EXCHANGE =
            "ecommerce.notifications.dlx";

    @Bean
    TopicExchange orderExchange() {
        return new TopicExchange(ORDER_EXCHANGE, true, false);
    }

    @Bean
    TopicExchange notificationDeadLetterExchange() {
        return new TopicExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    Queue orderEmailQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(EMAIL_QUEUE + ".dlq")
                .build();
    }

    @Bean
    Queue orderEmailDeadLetterQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE + ".dlq").build();
    }

    @Bean
    Binding orderEmailDeadLetterBinding() {
        return BindingBuilder.bind(orderEmailDeadLetterQueue())
                .to(notificationDeadLetterExchange())
                .with(EMAIL_QUEUE + ".dlq");
    }

    @Bean
    Binding orderEmailBinding() {
        return BindingBuilder.bind(orderEmailQueue())
                .to(orderExchange())
                .with("order.confirmed.email");
    }

    @Bean
    Queue orderSmsQueue() {
        return QueueBuilder.durable(SMS_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(SMS_QUEUE + ".dlq")
                .build();
    }

    @Bean
    Queue orderSmsDeadLetterQueue() {
        return QueueBuilder.durable(SMS_QUEUE + ".dlq").build();
    }

    @Bean
    Binding orderSmsDeadLetterBinding() {
        return BindingBuilder.bind(orderSmsDeadLetterQueue())
                .to(notificationDeadLetterExchange())
                .with(SMS_QUEUE + ".dlq");
    }

    @Bean
    Binding orderSmsBinding() {
        return BindingBuilder.bind(orderSmsQueue())
                .to(orderExchange())
                .with("order.confirmed.sms");
    }
}
