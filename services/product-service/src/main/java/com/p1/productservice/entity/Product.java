package com.p1.productservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import jakarta.persistence.Column;

@Entity
@Table(name = "products")
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private String name;
	@Column(length = 2000)
	private String description;
	@Column(nullable = false)
	private String category;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;
	private String imageUrl;
	@Column(nullable = false)
	private String status = "ACTIVE";

	public Product() {
	}

	public Product(String name, String description, String category, BigDecimal price, String imageUrl, String status) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.price = price;
		this.imageUrl = imageUrl;
		this.status = status;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String value) {
		this.name = value;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String value) {
		this.description = value;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String value) {
		this.category = value;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal value) {
		this.price = value;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String value) {
		this.imageUrl = value;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String value) {
		this.status = value;
	}
}
