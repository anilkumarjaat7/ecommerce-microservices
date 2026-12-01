package com.p1.orderservice.client;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name="cart-service")
public interface CartServiceClient {
 @GetMapping("/api/cart/{userId}") List<CartItem> getCart(@PathVariable("userId") String userId);
 @DeleteMapping("/api/cart/{userId}") void clearCart(@PathVariable("userId") String userId);
 record CartItem(Long productId,int quantity,BigDecimal unitPrice){}
}
