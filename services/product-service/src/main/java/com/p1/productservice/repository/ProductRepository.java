package com.p1.productservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.productservice.entity.Product;
public interface ProductRepository extends JpaRepository<Product,Long> {  }
