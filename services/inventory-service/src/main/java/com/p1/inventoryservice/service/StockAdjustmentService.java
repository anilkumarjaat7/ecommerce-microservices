package com.p1.inventoryservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.p1.inventoryservice.entity.Inventory;
import com.p1.inventoryservice.repository.InventoryRepository;

@Service
public class StockAdjustmentService {

    private final InventoryRepository inventoryRepository;

    public StockAdjustmentService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public boolean adjust(Long productId, int quantity, String action) {
        if (quantity < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantity must be positive");
        }

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> new Inventory(productId, 0));

        if ("REDUCE".equals(action)) {
            if (inventory.getQuantity() < quantity) {
                return false;
            }
            inventory.setQuantity(inventory.getQuantity() - quantity);
        } else if ("INCREASE".equals(action)) {
            inventory.setQuantity(inventory.getQuantity() + quantity);
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported stock action");
        }

        inventoryRepository.save(inventory);
        return true;
    }
}
