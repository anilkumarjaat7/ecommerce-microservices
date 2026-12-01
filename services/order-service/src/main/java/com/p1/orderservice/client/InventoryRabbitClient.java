package com.p1.orderservice.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryRabbitClient {

    private static final String INVENTORY_COMMAND_QUEUE =
            "inventory.stock.command";

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public InventoryRabbitClient(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void adjust(Long productId, int quantity, String action) {
        try {
            String request = objectMapper.writeValueAsString(
                    new StockCommand(productId, quantity, action));
            Object response = rabbitTemplate.convertSendAndReceive(
                    "", INVENTORY_COMMAND_QUEUE, request);
            if (!(response instanceof String responseJson)) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Inventory service did not respond");
            }

            StockResult result = objectMapper.readValue(
                    responseJson, StockResult.class);
            if (!result.success()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        result.message() == null
                                ? "Inventory update failed"
                                : result.message());
            }
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Could not serialize inventory request", e);
        } catch (AmqpException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Inventory service is unavailable", e);
        }
    }

    public record StockCommand(Long productId, int quantity, String action) {}

    public record StockResult(boolean success, String message) {}
}
