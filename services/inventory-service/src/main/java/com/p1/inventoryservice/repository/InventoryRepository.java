package com.p1.inventoryservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.inventoryservice.entity.Inventory;
public interface InventoryRepository extends JpaRepository<Inventory,Long> { Optional<Inventory> findByProductId(Long productId); }
