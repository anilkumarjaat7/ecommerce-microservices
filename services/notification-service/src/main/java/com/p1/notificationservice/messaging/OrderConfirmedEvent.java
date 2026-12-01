package com.p1.notificationservice.messaging;

import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmedEvent(
        String eventId,
        Long orderId,
        String userId,
        String email,
        String phone,
        BigDecimal totalAmount,
        List<OrderLine> items) {

    public record OrderLine(
            Long productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {}
}
