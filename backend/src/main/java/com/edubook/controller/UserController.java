package com.edubook.controller;

import com.edubook.entity.User;
import com.edubook.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService;

    // Basic CRUD Operations
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<Map<String, Object>> userData = users.stream()
                .map(this::convertUserToMap)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(userData);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(id, user);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (userService.existsById(id)) {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Profile Management
    @GetMapping("/{id}/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(@PathVariable Long id) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("name", user.getName());
            profile.put("email", user.getEmail());
            profile.put("phoneNumber", user.getPhoneNumber());
            profile.put("profileImageUrl", user.getProfileImageUrl());
            profile.put("bio", user.getBio());
            profile.put("role", user.getRole());
            profile.put("totalCoursesEnrolled", user.getTotalCoursesEnrolled());
            profile.put("totalTestsTaken", user.getTotalTestsTaken());
            profile.put("averageScore", user.getAverageScore());
            profile.put("timezone", user.getTimezone());
            profile.put("language", user.getLanguage());
            profile.put("lastLogin", user.getLastLogin());
            profile.put("createdAt", user.getCreatedAt());
            return ResponseEntity.ok(profile);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @PathVariable Long id, 
            @RequestBody Map<String, String> passwordData) {
        try {
            String currentPassword = passwordData.get("currentPassword");
            String newPassword = passwordData.get("newPassword");
            
            userService.changePassword(id, currentPassword, newPassword);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password changed successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Role and Permission Management
    @PutMapping("/{id}/role")
    public ResponseEntity<User> updateUserRole(@PathVariable Long id, @RequestParam String role) {
        try {
            User user = userService.updateUserRole(id, role);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/enable")
    public ResponseEntity<User> enableUser(@PathVariable Long id) {
        try {
            User user = userService.enableUser(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<User> disableUser(@PathVariable Long id) {
        try {
            User user = userService.disableUser(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/unlock")
    public ResponseEntity<User> unlockUser(@PathVariable Long id) {
        try {
            User user = userService.unlockUser(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Query Endpoints
    @GetMapping("/role/{role}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable String role) {
        List<User> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/active")
    public ResponseEntity<List<User>> getActiveUsers() {
        List<User> users = userService.getActiveUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/inactive")
    public ResponseEntity<List<User>> getInactiveUsers() {
        List<User> users = userService.getInactiveUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/verified")
    public ResponseEntity<List<User>> getVerifiedUsers() {
        List<User> users = userService.getVerifiedUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/unverified")
    public ResponseEntity<List<User>> getUnverifiedUsers() {
        List<User> users = userService.getUnverifiedUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/locked")
    public ResponseEntity<List<User>> getLockedUsers() {
        List<User> users = userService.getLockedUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<User>> getRecentUsers() {
        List<User> users = userService.getRecentUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search")
    public ResponseEntity<List<User>> searchUsers(@RequestParam String keyword) {
        List<User> users = userService.searchUsers(keyword);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search/role")
    public ResponseEntity<List<User>> searchUsersByRole(
            @RequestParam String keyword, 
            @RequestParam String role) {
        List<User> users = userService.searchUsersByRole(keyword, role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/minimum-courses")
    public ResponseEntity<List<User>> getUsersWithMinimumCourses(@RequestParam Integer minCourses) {
        List<User> users = userService.getUsersWithMinimumCourses(minCourses);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/minimum-tests")
    public ResponseEntity<List<User>> getUsersWithMinimumTests(@RequestParam Integer minTests) {
        List<User> users = userService.getUsersWithMinimumTests(minTests);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/minimum-score")
    public ResponseEntity<List<User>> getUsersWithMinimumAverageScore(@RequestParam Double minScore) {
        List<User> users = userService.getUsersWithMinimumAverageScore(minScore);
        return ResponseEntity.ok(users);
    }

    // Statistics Endpoints
    @GetMapping("/statistics/counts")
    public ResponseEntity<Map<String, Object>> getUserStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.getAllUsers().size());
        stats.put("activeUsers", userService.getActiveUserCount());
        stats.put("verifiedUsers", userService.getVerifiedUserCount());
        stats.put("students", userService.getUserCountByRole("STUDENT"));
        stats.put("instructors", userService.getUserCountByRole("INSTRUCTOR"));
        stats.put("admins", userService.getUserCountByRole("ADMIN"));
        stats.put("recentUsers", userService.getRecentUserCount(LocalDateTime.now().minusDays(30)));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/statistics/averages")
    public ResponseEntity<Map<String, Object>> getUserAverages() {
        Map<String, Object> averages = new HashMap<>();
        averages.put("averageCoursesPerUser", userService.getAverageCoursesPerUser());
        averages.put("averageTestsPerUser", userService.getAverageTestsPerUser());
        averages.put("overallAverageScore", userService.getOverallAverageScore());
        return ResponseEntity.ok(averages);
    }

    @GetMapping("/count/role/{role}")
    public ResponseEntity<Long> getUserCountByRole(@PathVariable String role) {
        Long count = userService.getUserCountByRole(role);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/active")
    public ResponseEntity<Long> getActiveUserCount() {
        Long count = userService.getActiveUserCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/verified")
    public ResponseEntity<Long> getVerifiedUserCount() {
        Long count = userService.getVerifiedUserCount();
        return ResponseEntity.ok(count);
    }

    // Email Verification and Password Reset
    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam String token) {
        try {
            userService.verifyEmail(token);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Email verified successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestParam String email) {
        try {
            userService.initiatePasswordReset(email);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password reset instructions sent to your email");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @RequestParam String token, 
            @RequestParam String newPassword) {
        try {
            userService.resetPassword(token, newPassword);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password reset successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Statistics Update
    @PutMapping("/{id}/statistics")
    public ResponseEntity<User> updateUserStatistics(@PathVariable Long id) {
        try {
            User user = userService.updateUserStatistics(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Bulk Operations
    @PostMapping("/bulk")
    public ResponseEntity<List<User>> createBulkUsers(@RequestBody List<User> users) {
        try {
            List<User> savedUsers = userService.saveAll(users);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUsers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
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