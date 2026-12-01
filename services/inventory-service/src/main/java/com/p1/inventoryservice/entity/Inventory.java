package com.p1.inventoryservice.entity;
import jakarta.persistence.*;
import jakarta.persistence.Column;
@Entity
@Table(name="inventorys")
public class Inventory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long version;
    @Column(nullable=false,unique=true) private Long productId;
    @Column(nullable=false) private int quantity;
 public Inventory() {} public Inventory(Long productId,int quantity){this.productId=productId;this.quantity=quantity;}
 public Long getId(){return id;}
 public Long getProductId(){return productId;} public void setProductId(Long value){this.productId=value;}
 public int getQuantity(){return quantity;} public void setQuantity(int value){this.quantity=value;}
}
