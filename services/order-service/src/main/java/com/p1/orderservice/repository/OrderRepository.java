package com.p1.orderservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.orderservice.entity.Order;
public interface OrderRepository extends JpaRepository<Order,Long> { List<Order> findByUserId(String userId); }
