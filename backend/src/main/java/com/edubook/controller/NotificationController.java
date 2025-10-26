package com.edubook.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "http://localhost:3000")
public class NotificationController {

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllNotifications() {
        // Return mock notifications for now
        List<Map<String, Object>> notifications = new ArrayList<>();
        
        Map<String, Object> notification1 = new HashMap<>();
        notification1.put("id", 1L);
        notification1.put("title", "Welcome to EduBook");
        notification1.put("message", "Your admin account has been activated successfully!");
        notification1.put("type", "success");
        notification1.put("read", false);
        notification1.put("createdAt", LocalDateTime.now().minusHours(1));
        notifications.add(notification1);
        
        Map<String, Object> notification2 = new HashMap<>();
        notification2.put("id", 2L);
        notification2.put("title", "Course Created");
        notification2.put("message", "A new course has been created and is pending review.");
        notification2.put("type", "info");
        notification2.put("read", false);
        notification2.put("createdAt", LocalDateTime.now().minusMinutes(30));
        notifications.add(notification2);
        
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Notification marked as read");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/mark-all-read")
    public ResponseEntity<Map<String, Object>> markAllAsRead() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "All notifications marked as read");
        return ResponseEntity.ok(response);
    }
}