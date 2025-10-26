package com.edubook.service;

import com.edubook.dto.RegisterRequest;
import com.edubook.entity.User;
import com.edubook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.getEnabled() != null ? user.getEnabled() : true,
                user.isAccountNonExpired(),
                user.isCredentialsNonExpired(),
                user.isAccountNonLocked(),
                new ArrayList<>()
        );
    }

    // Basic CRUD operations
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User createUser(RegisterRequest registerRequest) {
        // Check if user already exists
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists with email: " + registerRequest.getEmail());
        }

        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole("STUDENT"); // Default role
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setVerificationToken(generateVerificationToken());

        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setName(userDetails.getName());
                    user.setPhoneNumber(userDetails.getPhoneNumber());
                    user.setBio(userDetails.getBio());
                    user.setProfileImageUrl(userDetails.getProfileImageUrl());
                    user.setTimezone(userDetails.getTimezone());
                    user.setLanguage(userDetails.getLanguage());
                    user.setNotificationSettings(userDetails.getNotificationSettings());
                    user.setPreferences(userDetails.getPreferences());
                    
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // Authentication and security related methods
    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    public User authenticateUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (!userOpt.isPresent()) {
            throw new RuntimeException("User not found");
        }
        
        User user = userOpt.get();
        
        // Check if account is locked
        if (user.isAccountLocked()) {
            throw new RuntimeException("Account is temporarily locked due to multiple failed login attempts");
        }
        
        // Check if account is enabled
        if (!user.getEnabled()) {
            throw new RuntimeException("Account is disabled");
        }
        
        // Verify password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            user.incrementLoginAttempts();
            
            if (user.getLoginAttempts() >= MAX_LOGIN_ATTEMPTS) {
                user.lockAccount(LOCK_DURATION_MINUTES);
            }
            
            userRepository.save(user);
            throw new RuntimeException("Invalid credentials");
        }
        
        // Successful login
        user.updateLastLogin();
        return userRepository.save(user);
    }

    public User verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));
        
        user.setEmailVerified(true);
        user.setVerificationToken(null);
        
        return userRepository.save(user);
    }

    public void initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        String resetToken = generateResetToken();
        user.setResetPasswordToken(resetToken);
        user.setResetPasswordExpires(LocalDateTime.now().plusHours(24)); // Token expires in 24 hours
        
        userRepository.save(user);
        
        // TODO: Send reset email (implement email service)
    }

    public User resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetPasswordToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired reset token"));
        
        if (user.getResetPasswordExpires().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token has expired");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpires(null);
        user.resetLoginAttempts(); // Reset login attempts on successful password reset
        
        return userRepository.save(user);
    }

    public User changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    // Role and permission management
    public User updateUserRole(Long userId, String role) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setRole(role);
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    public User enableUser(Long userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setEnabled(true);
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    public User disableUser(Long userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setEnabled(false);
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    public User unlockUser(Long userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.resetLoginAttempts();
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    // Query methods
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    public List<User> getActiveUsers() {
        return userRepository.findByEnabledTrue();
    }

    public List<User> getInactiveUsers() {
        return userRepository.findByEnabledFalse();
    }

    public List<User> getVerifiedUsers() {
        return userRepository.findByEmailVerifiedTrue();
    }

    public List<User> getUnverifiedUsers() {
        return userRepository.findByEmailVerifiedFalse();
    }

    public List<User> searchUsers(String keyword) {
        return userRepository.searchUsers(keyword);
    }

    public List<User> searchUsersByRole(String keyword, String role) {
        return userRepository.searchUsersByRole(keyword, role);
    }

    public List<User> getRecentUsers() {
        return userRepository.findRecentUsers();
    }

    public List<User> getUsersLoggedInSince(LocalDateTime since) {
        return userRepository.findUsersLoggedInSince(since);
    }

    public List<User> getLockedUsers() {
        return userRepository.findLockedUsers(LocalDateTime.now());
    }

    public List<User> getUsersWithMinimumCourses(Integer minCourses) {
        return userRepository.findUsersWithMinimumCourses(minCourses);
    }

    public List<User> getUsersWithMinimumTests(Integer minTests) {
        return userRepository.findUsersWithMinimumTests(minTests);
    }

    public List<User> getUsersWithMinimumAverageScore(Double minScore) {
        return userRepository.findUsersWithMinimumAverageScore(minScore);
    }

    // Statistics methods
    public Long getUserCountByRole(String role) {
        return userRepository.countByRole(role);
    }

    public Long getActiveUserCount() {
        return userRepository.countActiveUsers();
    }

    public Long getVerifiedUserCount() {
        return userRepository.countVerifiedUsers();
    }

    public Long getRecentUserCount(LocalDateTime since) {
        return userRepository.countUsersRegisteredSince(since);
    }

    public Double getAverageCoursesPerUser() {
        return userRepository.getAverageCoursesEnrolledPerUser();
    }

    public Double getAverageTestsPerUser() {
        return userRepository.getAverageTestsTakenPerUser();
    }

    public Double getOverallAverageScore() {
        return userRepository.getOverallAverageScore();
    }

    public User updateUserStatistics(Long userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.updateStatistics();
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    // Helper methods
    private String generateVerificationToken() {
        return UUID.randomUUID().toString();
    }

    private String generateResetToken() {
        return UUID.randomUUID().toString();
    }

    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    public List<User> saveAll(List<User> users) {
        return userRepository.saveAll(users);
    }
}