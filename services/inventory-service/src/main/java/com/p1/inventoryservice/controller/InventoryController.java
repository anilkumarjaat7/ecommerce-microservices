package com.p1.inventoryservice.controller;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.inventoryservice.entity.Inventory;
import com.p1.inventoryservice.repository.InventoryRepository;
import com.p1.inventoryservice.service.StockAdjustmentService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
	private final InventoryRepository repo;
	private final StockAdjustmentService stockAdjustmentService;

	public InventoryController(
			InventoryRepository repo,
			StockAdjustmentService stockAdjustmentService) {
		this.repo = repo;
		this.stockAdjustmentService = stockAdjustmentService;
	}

	@GetMapping("/{productId}")
	public Inventory getProduct(@PathVariable Long productId) {
		return repo.findByProductId(productId).orElseGet(() -> new Inventory(productId, 0));
	}

	@PostMapping("/{productId}/stock")
	public Inventory add(@PathVariable Long productId, @RequestParam int quantity) {
		if (quantity < 0)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be non-negative");
		if (quantity == 0) {
			Inventory i = repo.findByProductId(productId)
					.orElse(new Inventory(productId, 0));
			return repo.save(i);
		}
		stockAdjustmentService.adjust(productId, quantity, "INCREASE");
		return repo.findByProductId(productId).orElseThrow();
	}

	@PutMapping("/{productId}/stock")
	public Inventory update(@PathVariable Long productId, @RequestParam int quantity) {
		if (quantity < 0)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity cannot be negative");
		Inventory i = repo.findByProductId(productId).orElse(new Inventory(productId, 0));
		i.setQuantity(quantity);
		return repo.save(i);
	}

	@PostMapping("/{productId}/reduce")
	public Inventory reduce(@PathVariable Long productId, @RequestParam int quantity) {
		if (quantity < 1
				|| !stockAdjustmentService.adjust(productId, quantity, "REDUCE"))
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
		return repo.findByProductId(productId).orElseThrow();
	}

	@PostMapping("/{productId}/increase")
	public Inventory increase(@PathVariable Long productId, @RequestParam int quantity) {
		stockAdjustmentService.adjust(productId, quantity, "INCREASE");
		return repo.findByProductId(productId).orElseThrow();
	}
}
