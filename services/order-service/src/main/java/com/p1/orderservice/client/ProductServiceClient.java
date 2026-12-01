package com.p1.orderservice.client;
import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name="product-service")
public interface ProductServiceClient {
 @GetMapping("/api/products/{id}") Product getProduct(@PathVariable("id") Long id);
 record Product(Long id,String name,String status,BigDecimal price){}
}
