package com.p1.orderservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.p1.orderservice.entity.OrderOutboxMessage;

public interface OrderOutboxRepository
        extends JpaRepository<OrderOutboxMessage, Long> {

    List<OrderOutboxMessage> findTop100ByPublishedFalseOrderByIdAsc();
}
