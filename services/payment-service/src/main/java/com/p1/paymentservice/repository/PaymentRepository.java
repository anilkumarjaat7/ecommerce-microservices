package com.p1.paymentservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.paymentservice.entity.Payment;
public interface PaymentRepository extends JpaRepository<Payment,Long> { Optional<Payment> findByOrderId(Long orderId); }
