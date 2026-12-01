package com.p1.productservice.controller;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.productservice.entity.Product;
import com.p1.productservice.repository.ProductRepository;

@RestController
@RequestMapping("/api/products")
public class ProductController {
	private final ProductRepository repo;

	public ProductController(ProductRepository repo) {
		this.repo = repo;
	}

	@GetMapping
	public List<Product> all(@RequestParam(required = false) String search,
			@RequestParam(required = false) String category) {
		return repo.findAll().stream()
				.filter(p -> search == null || p.getName().toLowerCase().contains(search.toLowerCase()))
				.filter(p -> category == null || p.getCategory().equalsIgnoreCase(category)).toList();
	}

	@GetMapping("/{id}")
	public Product get(@PathVariable Long id) {
		return repo.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
	}

	@PostMapping
	public Product create(@RequestBody ProductRequest r) {
		validate(r);
		return repo.save(new Product(r.name(), r.description(), r.category(), r.price(), r.imageUrl(),
				r.status() == null ? "ACTIVE" : r.status()));
	}

	@PutMapping("/{id}")
	public Product update(@PathVariable Long id, @RequestBody ProductRequest r) {
		Product p = get(id);
		validate(r);
		p.setName(r.name());
		p.setDescription(r.description());
		p.setCategory(r.category());
		p.setPrice(r.price());
		p.setImageUrl(r.imageUrl());
		if (r.status() != null)
			p.setStatus(r.status());
		return repo.save(p);
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		repo.delete(get(id));
	}

	private void validate(ProductRequest request) {
		if (request.name() == null || request.name().isBlank() || request.category() == null
				|| request.category().isBlank() || request.price() == null || request.price().signum() < 0)
			throw new IllegalArgumentException("Name, category and non-negative price are required");
	}

	public record ProductRequest(String name, String description, String category, BigDecimal price, String imageUrl,
			String status) {
	}
}
