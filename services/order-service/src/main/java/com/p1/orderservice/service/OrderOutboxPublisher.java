package com.p1.orderservice.service;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.p1.orderservice.entity.OrderOutboxMessage;
import com.p1.orderservice.repository.OrderOutboxRepository;

import static com.p1.orderservice.config.RabbitConfig.ORDER_EXCHANGE;

@Component
public class OrderOutboxPublisher {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderOutboxPublisher.class);

    private final OrderOutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public OrderOutboxPublisher(
            OrderOutboxRepository outboxRepository,
            RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "${app.rabbitmq.outbox-poll-ms:1000}")
    public void publishPendingEvents() {
        for (OrderOutboxMessage message
                : outboxRepository.findTop100ByPublishedFalseOrderByIdAsc()) {
            publish(message);
        }
    }

    private void publish(OrderOutboxMessage message) {
        CorrelationData correlationData =
                new CorrelationData("order-outbox-" + message.getId());
        try {
            rabbitTemplate.convertAndSend(
                    ORDER_EXCHANGE,
                    message.getRoutingKey(),
                    message.getPayload(),
                    correlationData);

            CorrelationData.Confirm confirm =
                    correlationData.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirm.isAck() || correlationData.getReturned() != null) {
                throw new IllegalStateException(
                        "RabbitMQ did not route order event " + message.getId());
            }

            message.setPublished(true);
            outboxRepository.save(message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Interrupted while publishing order outbox event {}",
                    message.getId(), e);
        } catch (AmqpException | DataAccessException
                 | ExecutionException | TimeoutException
                 | IllegalStateException e) {
            logger.error("Could not publish order outbox event {}",
                    message.getId(), e);
        }
    }
}
