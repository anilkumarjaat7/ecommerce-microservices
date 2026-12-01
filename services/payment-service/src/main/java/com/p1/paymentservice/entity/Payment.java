package com.p1.paymentservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import jakarta.persistence.Column;

@Entity
@Table(name = "payments")
public class Payment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true)
	private Long orderId;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;
	@Column(nullable = false)
	private String status;

	public Payment() {
	}

	public Payment(Long orderId, BigDecimal amount, String status) {
		this.orderId = orderId;
		this.amount = amount;
		this.status = status;
	}

	public Long getId() {
		return id;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long value) {
		this.orderId = value;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal value) {
		this.amount = value;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String value) {
		this.status = value;
	}
}
