package com.p1.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/api/users/{email}")
    UserProfile getByEmail(@PathVariable("email") String email);

    record UserProfile(String email, String fullName, String phone, String address) {}
}
