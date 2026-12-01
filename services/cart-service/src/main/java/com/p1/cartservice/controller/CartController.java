package com.p1.cartservice.controller;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.cartservice.entity.Cart;
import com.p1.cartservice.repository.CartRepository;
@RestController
@RequestMapping("/api/cart")
public class CartController {
 private final CartRepository repo;
 public CartController(CartRepository repo){this.repo=repo;}
    @GetMapping("/{userId}") public List<Cart> get(@PathVariable String userId){return repo.findByUserId(userId);}
    @GetMapping("/{userId}/total") public BigDecimal total(@PathVariable String userId){return get(userId).stream().map(c->c.getUnitPrice().multiply(BigDecimal.valueOf(c.getQuantity()))).reduce(BigDecimal.ZERO,BigDecimal::add);}
    @PostMapping("/{userId}/items") public Cart add(@PathVariable String userId,@RequestBody CartRequest r){if(r.quantity()<1||r.unitPrice()==null||r.unitPrice().signum()<0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Valid quantity and price are required");Cart item=repo.findByUserIdAndProductId(userId,r.productId()).orElse(new Cart(userId,r.productId(),0,r.unitPrice()));item.setQuantity(item.getQuantity()+r.quantity());item.setUnitPrice(r.unitPrice());return repo.save(item);}
    @PutMapping("/{userId}/items/{productId}") public Cart update(@PathVariable String userId,@PathVariable Long productId,@RequestParam int quantity){if(quantity<1)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be positive");Cart item=repo.findByUserIdAndProductId(userId,productId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));item.setQuantity(quantity);return repo.save(item);}
    @DeleteMapping("/{userId}/items/{productId}") public void remove(@PathVariable String userId,@PathVariable Long productId){repo.deleteByUserIdAndProductId(userId,productId);}
    @DeleteMapping("/{userId}") public void clear(@PathVariable String userId){repo.deleteByUserId(userId);}
    public record CartRequest(Long productId,int quantity,BigDecimal unitPrice){}
}
