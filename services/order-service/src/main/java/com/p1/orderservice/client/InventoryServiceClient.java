package com.p1.orderservice.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
@FeignClient(name="inventory-service")
public interface InventoryServiceClient {
 @PostMapping("/api/inventory/{productId}/reduce") void reduce(@PathVariable("productId") Long productId,@RequestParam("quantity") int quantity);
 @PostMapping("/api/inventory/{productId}/increase") void increase(@PathVariable("productId") Long productId,@RequestParam("quantity") int quantity);
}
