package com.p1.orderservice.service;

import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.p1.orderservice.entity.Order;
import com.p1.orderservice.entity.OrderOutboxMessage;
import com.p1.orderservice.repository.OrderOutboxRepository;
import com.p1.orderservice.repository.OrderRepository;

@Service
public class OrderOutboxPersistence {

    private final OrderRepository orderRepository;
    private final OrderOutboxRepository outboxRepository;

    public OrderOutboxPersistence(
            OrderRepository orderRepository,
            OrderOutboxRepository outboxRepository) {
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public Order saveOrderAndEvents(
            Order order,
            Function<Order, List<OrderOutboxMessage>> eventFactory) {
        Order savedOrder = orderRepository.save(order);
        outboxRepository.saveAll(eventFactory.apply(savedOrder));
        return savedOrder;
    }
}
