package com.p1.userservice.controller;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.userservice.entity.User;
import com.p1.userservice.repository.UserRepository;
@RestController
@RequestMapping("/api/users")
public class UserController {
 private final UserRepository repo;
 public UserController(UserRepository repo){this.repo=repo;}
    @GetMapping("/{email}") public User get(@PathVariable String email){return repo.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
    @PutMapping("/{email}") public User update(@PathVariable String email,@RequestBody ProfileRequest r){User u=repo.findByEmail(email).orElse(new User(email,null,null,null));u.setFullName(r.fullName());u.setPhone(r.phone());u.setAddress(r.address());return repo.save(u);}
    public record ProfileRequest(String fullName,String phone,String address){}
}
