package com.p1.notificationservice.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.p1.notificationservice.entity.Notification;
public interface NotificationRepository extends JpaRepository<Notification,Long> {
    List<Notification> findByUserIdOrderByIdDesc(String userId);
    boolean existsByEventIdAndChannel(String eventId, String channel);
}
