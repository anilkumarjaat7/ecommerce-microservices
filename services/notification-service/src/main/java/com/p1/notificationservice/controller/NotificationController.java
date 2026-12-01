package com.p1.notificationservice.controller;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.p1.notificationservice.entity.Notification;
import com.p1.notificationservice.repository.NotificationRepository;
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
 private final NotificationRepository repo;
 public NotificationController(NotificationRepository repo){this.repo=repo;}
    @PostMapping public Notification send(@RequestBody NotificationRequest r){if(r.userId()==null||r.type()==null||r.message()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User, type and message required");Notification n=repo.save(new Notification(r.userId(),r.type(),r.message()));System.out.println("Notification ["+n.getType()+"] for "+n.getUserId()+": "+n.getMessage());return n;}
    @GetMapping("/user/{userId}") public List<Notification> byUser(@PathVariable String userId){return repo.findByUserIdOrderByIdDesc(userId);}
    public record NotificationRequest(String userId,String type,String message){}
}
