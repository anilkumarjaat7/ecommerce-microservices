package com.p1.orderservice.controller;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.orderservice.entity.Order;
import com.p1.orderservice.repository.OrderRepository;
import com.p1.orderservice.service.OrderWorkflowService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
	private final OrderRepository repo;
	private final OrderWorkflowService workflow;

	public OrderController(OrderRepository repo, OrderWorkflowService workflow) {
		this.repo = repo;
		this.workflow = workflow;
	}

	@PostMapping
	public Order create(@RequestParam String userId,
			@RequestHeader(name = "X-Authenticated-User", required = false) String authenticatedUser) {
		if (authenticatedUser != null && !authenticatedUser.equalsIgnoreCase(userId))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Order user must match authenticated user");
		return workflow.createFromCart(userId);
	}

	@GetMapping("/{id}")
	public Order get(@PathVariable Long id, @RequestHeader(name = "X-Authenticated-User", required = false) String user,
			@RequestHeader(name = "X-Authenticated-Role", required = false) String role) {
		Order order = repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
		if (!"ADMIN".equals(role) && !order.getUserId().equalsIgnoreCase(user == null ? "" : user))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You may only view your own order");
		return order;
	}

	@GetMapping
	public List<Order> all(@RequestHeader(name = "X-Authenticated-Role", required = false) String role) {
		if (!"ADMIN".equals(role))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role required");
		return repo.findAll();
	}

	@GetMapping("/mine/{userId}")
	public List<Order> mine(@PathVariable String userId,
			@RequestHeader(name = "X-Authenticated-User", required = false) String user,
			@RequestHeader(name = "X-Authenticated-Role", required = false) String role) {
		if (!"ADMIN".equals(role) && !userId.equalsIgnoreCase(user == null ? "" : user))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You may only view your own orders");
		return repo.findByUserId(userId);
	}

	@PutMapping("/{id}/status")
	public Order status(@PathVariable Long id, @RequestParam String status,
			@RequestHeader(name = "X-Authenticated-Role", required = false) String role) {
		if (!"ADMIN".equals(role))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role required");
		String normalized = status.toUpperCase();
		if (!List.of("PENDING", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED").contains(normalized))
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported order status");
		Order o = repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
		o.setStatus(normalized);
		return repo.save(o);
	}

	@PostMapping("/{id}/cancel")
	public Order cancel(@PathVariable Long id,
			@RequestHeader(name = "X-Authenticated-User", required = false) String user,
			@RequestHeader(name = "X-Authenticated-Role", required = false) String role) {
		Order order = repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
		if (!"ADMIN".equals(role) && !order.getUserId().equalsIgnoreCase(user == null ? "" : user))
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You may only cancel your own order");
		return workflow.cancel(id);
	}
}
