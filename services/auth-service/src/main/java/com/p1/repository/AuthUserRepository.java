package com.p1.repository;



import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.p1.entity.AuthUser;


public interface AuthUserRepository
        extends JpaRepository<AuthUser, Long> {

    Optional<AuthUser> findByEmail(String email);

    boolean existsByEmail(String email);

}