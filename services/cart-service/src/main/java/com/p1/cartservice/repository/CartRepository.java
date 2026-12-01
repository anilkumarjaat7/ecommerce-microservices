package com.p1.cartservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.cartservice.entity.Cart;
public interface CartRepository extends JpaRepository<Cart,Long> { List<Cart> findByUserId(String userId); Optional<Cart> findByUserIdAndProductId(String userId,Long productId); void deleteByUserIdAndProductId(String userId,Long productId); void deleteByUserId(String userId); }
