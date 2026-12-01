package com.p1.paymentservice.controller;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.paymentservice.entity.Payment;
import com.p1.paymentservice.repository.PaymentRepository;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
	private final PaymentRepository repo;

	public PaymentController(PaymentRepository repo) {
		this.repo = repo;
	}

	@PostMapping
	public Payment initiate(@RequestBody PaymentRequest r) {
		if (r.orderId() == null || r.amount() == null || r.amount().signum() < 0)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid order and amount required");
		if (repo.findByOrderId(r.orderId()).isPresent())
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment already exists for order");
		String status = r.simulateFailure() ? "FAILED" : "SUCCESS";
		return repo.save(new Payment(r.orderId(), r.amount(), status));
	}

	@GetMapping("/order/{orderId}")
	public Payment get(@PathVariable Long orderId) {
		return repo.findByOrderId(orderId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
	}

	@PostMapping("/order/{orderId}/refund")
	public Payment refund(@PathVariable Long orderId) {
		Payment p = get(orderId);
		if (!p.getStatus().equals("SUCCESS"))
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only successful payments can be refunded");
		p.setStatus("REFUNDED");
		return repo.save(p);
	}

	public record PaymentRequest(Long orderId, BigDecimal amount, boolean simulateFailure) {
	}
}
