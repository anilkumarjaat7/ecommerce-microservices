package com.p1.orderservice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.p1.orderservice.client.CartServiceClient;
import com.p1.orderservice.client.InventoryRabbitClient;
import com.p1.orderservice.client.ProductServiceClient;
import com.p1.orderservice.client.UserServiceClient;
import com.p1.orderservice.entity.Order;
import com.p1.orderservice.entity.OrderOutboxMessage;
import com.p1.orderservice.repository.OrderRepository;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderWorkflowService {

    private static final Logger logger =
            LoggerFactory.getLogger(OrderWorkflowService.class);
    private static final String EMAIL_ROUTING_KEY = "order.confirmed.email";
    private static final String SMS_ROUTING_KEY = "order.confirmed.sms";

    private final OrderRepository orders;
    private final ObjectMapper mapper;
    private final CartServiceClient carts;
    private final ProductServiceClient products;
    private final InventoryRabbitClient inventory;
    private final UserServiceClient users;
    private final OrderOutboxPersistence orderPersistence;

    public OrderWorkflowService(
            OrderRepository orders,
            ObjectMapper mapper,
            CartServiceClient carts,
            ProductServiceClient products,
            InventoryRabbitClient inventory,
            UserServiceClient users,
            OrderOutboxPersistence orderPersistence) {
        this.orders = orders;
        this.mapper = mapper;
        this.carts = carts;
        this.products = products;
        this.inventory = inventory;
        this.users = users;
        this.orderPersistence = orderPersistence;
    }

    public Order createFromCart(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "userId is required");
        }

        UserServiceClient.UserProfile profile;
        try {
            profile = users.getByEmail(userId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Create your customer profile before ordering", e);
        } catch (FeignException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Customer profile service is unavailable", e);
        }

        if (profile.phone() == null || profile.phone().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Add a phone number to your customer profile before ordering");
        }
        if (!profile.phone().matches("^\\+[1-9]\\d{7,14}$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer phone must use E.164 format, for example +15551234567");
        }

        List<CartServiceClient.CartItem> cart = carts.getCart(userId);
        if (cart == null || cart.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        List<OrderItem> snapshot = new ArrayList<>();
        List<CartServiceClient.CartItem> reserved = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        try {
            for (CartServiceClient.CartItem item : cart) {
                if (item.quantity() < 1) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Invalid cart quantity");
                }

                ProductServiceClient.Product product =
                        products.getProduct(item.productId());
                if (product == null
                        || !"ACTIVE".equalsIgnoreCase(product.status())) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Product is unavailable");
                }

                inventory.adjust(
                        item.productId(), item.quantity(), "REDUCE");
                reserved.add(item);

                BigDecimal line = product.price().multiply(
                        BigDecimal.valueOf(item.quantity()));
                total = total.add(line);
                snapshot.add(new OrderItem(
                        item.productId(),
                        product.name(),
                        item.quantity(),
                        product.price(),
                        line));
            }
        } catch (RuntimeException e) {
            restore(reserved);
            throw e;
        }

        final String itemsJson;
        try {
            itemsJson = mapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            restore(reserved);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not store order items", e);
        }

        Order order = new Order(userId, itemsJson, total);
        order.setStatus("CONFIRMED");

        try {
            Order saved = orderPersistence.saveOrderAndEvents(
                    order, persistedOrder -> createOutboxEvents(
                            persistedOrder, profile, snapshot));
            carts.clearCart(userId);
            return saved;
        } catch (RuntimeException e) {
            if (order.getId() == null
                    || orders.findById(order.getId()).isEmpty()) {
                restore(reserved);
            }
            throw e;
        }
    }

    private List<OrderOutboxMessage> createOutboxEvents(
            Order order,
            UserServiceClient.UserProfile profile,
            List<OrderItem> items) {
        List<OrderConfirmedEvent.OrderLine> lines = items.stream()
                .map(item -> new OrderConfirmedEvent.OrderLine(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        item.unitPrice(),
                        item.lineTotal()))
                .toList();
        OrderConfirmedEvent event = new OrderConfirmedEvent(
                UUID.randomUUID().toString(),
                order.getId(),
                order.getUserId(),
                profile.email(),
                profile.phone(),
                order.getTotalAmount(),
                lines);

        try {
            String payload = mapper.writeValueAsString(event);
            return List.of(
                    outboxMessage(EMAIL_ROUTING_KEY, payload),
                    outboxMessage(SMS_ROUTING_KEY, payload));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Could not create order notification events", e);
        }
    }

    private OrderOutboxMessage outboxMessage(
            String routingKey, String payload) {
        OrderOutboxMessage message = new OrderOutboxMessage();
        message.setRoutingKey(routingKey);
        message.setPayload(payload);
        return message;
    }

    private void restore(List<CartServiceClient.CartItem> items) {
        for (CartServiceClient.CartItem item : items) {
            try {
                inventory.adjust(
                        item.productId(), item.quantity(), "INCREASE");
            } catch (RuntimeException e) {
                logger.error(
                        "Could not restore inventory for product {}",
                        item.productId(), e);
            }
        }
    }

    public Order cancel(Long orderId) {
        Order order = orders.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));
        if ("CANCELLED".equals(order.getStatus())) {
            return order;
        }
        if ("SHIPPED".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Shipped orders cannot be cancelled");
        }

        try {
            OrderItem[] items = mapper.readValue(
                    order.getItemsJson(), OrderItem[].class);
            for (OrderItem item : items) {
                inventory.adjust(
                        item.productId(), item.quantity(), "INCREASE");
            }
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not read order item snapshot", e);
        }

        order.setStatus("CANCELLED");
        return orders.save(order);
    }

    public record OrderItem(
            Long productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {}
}
