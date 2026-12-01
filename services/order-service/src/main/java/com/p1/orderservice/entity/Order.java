package com.p1.orderservice.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import jakarta.persistence.Column;
@Entity
@Table(name="customer_orders")
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String userId;
    @Column(nullable=false, length=4000) private String itemsJson;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal totalAmount;
    @Column(nullable=false) private String status = "PENDING";
 public Order() {} public Order(String userId,String itemsJson,BigDecimal totalAmount){this.userId=userId;this.itemsJson=itemsJson;this.totalAmount=totalAmount;this.status="PENDING";}
 public Long getId(){return id;}
 public String getUserId(){return userId;} public void setUserId(String value){this.userId=value;}
 public String getItemsJson(){return itemsJson;} public void setItemsJson(String value){this.itemsJson=value;}
 public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal value){this.totalAmount=value;}
 public String getStatus(){return status;} public void setStatus(String value){this.status=value;}
}
