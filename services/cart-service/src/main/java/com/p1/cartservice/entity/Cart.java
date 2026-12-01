package com.p1.cartservice.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import jakarta.persistence.Column;
@Entity
@Table(name="carts")
public class Cart {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String userId;
    @Column(nullable=false) private Long productId;
    @Column(nullable=false) private int quantity;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal unitPrice;
 public Cart() {} public Cart(String userId,Long productId,int quantity,BigDecimal unitPrice){this.userId=userId;this.productId=productId;this.quantity=quantity;this.unitPrice=unitPrice;}
 public Long getId(){return id;}
 public String getUserId(){return userId;} public void setUserId(String value){this.userId=value;}
 public Long getProductId(){return productId;} public void setProductId(Long value){this.productId=value;}
 public int getQuantity(){return quantity;} public void setQuantity(int value){this.quantity=value;}
 public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal value){this.unitPrice=value;}
}
