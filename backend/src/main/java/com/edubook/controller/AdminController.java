package com.edubook.controller;

import com.edubook.entity.User;
import com.edubook.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersForAdmin() {
        List<User> users = userService.getAllUsers();
        List<Map<String, Object>> userData = users.stream()
                .map(this::convertUserToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(userData);
    }

    // Helper method to convert User entity to Map to avoid serialization issues
    private Map<String, Object> convertUserToMap(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("name", user.getName());
        userMap.put("email", user.getEmail());
        userMap.put("role", user.getRole());
        userMap.put("enabled", user.getEnabled());
        userMap.put("emailVerified", user.getEmailVerified());
        userMap.put("phoneNumber", user.getPhoneNumber());
        userMap.put("bio", user.getBio());
        userMap.put("profileImageUrl", user.getProfileImageUrl());
        userMap.put("language", user.getLanguage());
        userMap.put("timezone", user.getTimezone());
        userMap.put("totalCoursesEnrolled", user.getTotalCoursesEnrolled());
        userMap.put("totalTestsTaken", user.getTotalTestsTaken());
        userMap.put("averageScore", user.getAverageScore());
        userMap.put("lastLogin", user.getLastLogin());
        userMap.put("createdAt", user.getCreatedAt());
        userMap.put("updatedAt", user.getUpdatedAt());
        return userMap;
    }
}