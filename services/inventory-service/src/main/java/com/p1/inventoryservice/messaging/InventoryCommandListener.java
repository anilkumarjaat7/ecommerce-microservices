package com.p1.inventoryservice.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.p1.inventoryservice.service.StockAdjustmentService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.p1.inventoryservice.config.RabbitConfig.STOCK_COMMAND_QUEUE;

@Component
public class InventoryCommandListener {

    private final ObjectMapper objectMapper;
    private final StockAdjustmentService stockAdjustmentService;

    public InventoryCommandListener(
            ObjectMapper objectMapper,
            StockAdjustmentService stockAdjustmentService) {
        this.objectMapper = objectMapper;
        this.stockAdjustmentService = stockAdjustmentService;
    }

    @RabbitListener(queues = STOCK_COMMAND_QUEUE)
    public String adjust(String json) {
        try {
            StockCommand command =
                    objectMapper.readValue(json, StockCommand.class);
            boolean success = stockAdjustmentService.adjust(
                    command.productId(), command.quantity(), command.action());
            return objectMapper.writeValueAsString(new StockResult(
                    success,
                    success ? "Stock updated" : "Insufficient stock"));
        } catch (JsonProcessingException e) {
            throw new AmqpRejectAndDontRequeueException(
                    "Invalid inventory command", e);
        }
    }

    public record StockCommand(Long productId, int quantity, String action) {}

    public record StockResult(boolean success, String message) {}
}
