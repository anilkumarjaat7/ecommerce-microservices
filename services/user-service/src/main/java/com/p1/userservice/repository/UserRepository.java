package com.p1.userservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.userservice.entity.User;
public interface UserRepository extends JpaRepository<User,Long> { Optional<User> findByEmail(String email); }
