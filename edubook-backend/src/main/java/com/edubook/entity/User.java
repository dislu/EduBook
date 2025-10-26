package com.edubook.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(length = 1000)
    private String bio;

    @Column
    private String role = "STUDENT"; // STUDENT, INSTRUCTOR, ADMIN

    @Column
    private Boolean enabled = true;

    @Column(name = "email_verified")
    private Boolean emailVerified = false;

    @Column(name = "verification_token")
    private String verificationToken;

    @Column(name = "reset_password_token")
    private String resetPasswordToken;

    @Column(name = "reset_password_expires")
    private LocalDateTime resetPasswordExpires;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "login_attempts")
    private Integer loginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column
    private String preferences; // JSON string for user preferences

    @Column(name = "total_courses_enrolled")
    private Integer totalCoursesEnrolled = 0;

    @Column(name = "total_tests_taken")
    private Integer totalTestsTaken = 0;

    @Column(name = "average_score")
    private Double averageScore = 0.0;

    @Column
    private String timezone = "UTC";

    @Column
    private String language = "en";

    @Column(name = "notification_settings")
    private String notificationSettings; // JSON for notification preferences

    // Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Enrollment> enrollments = new HashSet<>();

    @OneToMany(mappedBy = "instructor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Course> coursesCreated = new HashSet<>();

    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Test> testsCreated = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<TestResult> testResults = new HashSet<>();

    // Constructors
    public User() {}

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public String getVerificationToken() {
        return verificationToken;
    }

    public void setVerificationToken(String verificationToken) {
        this.verificationToken = verificationToken;
    }

    public String getResetPasswordToken() {
        return resetPasswordToken;
    }

    public void setResetPasswordToken(String resetPasswordToken) {
        this.resetPasswordToken = resetPasswordToken;
    }

    public LocalDateTime getResetPasswordExpires() {
        return resetPasswordExpires;
    }

    public void setResetPasswordExpires(LocalDateTime resetPasswordExpires) {
        this.resetPasswordExpires = resetPasswordExpires;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public Integer getLoginAttempts() {
        return loginAttempts;
    }

    public void setLoginAttempts(Integer loginAttempts) {
        this.loginAttempts = loginAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public String getPreferences() {
        return preferences;
    }

    public void setPreferences(String preferences) {
        this.preferences = preferences;
    }

    public Integer getTotalCoursesEnrolled() {
        return totalCoursesEnrolled;
    }

    public void setTotalCoursesEnrolled(Integer totalCoursesEnrolled) {
        this.totalCoursesEnrolled = totalCoursesEnrolled;
    }

    public Integer getTotalTestsTaken() {
        return totalTestsTaken;
    }

    public void setTotalTestsTaken(Integer totalTestsTaken) {
        this.totalTestsTaken = totalTestsTaken;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getNotificationSettings() {
        return notificationSettings;
    }

    public void setNotificationSettings(String notificationSettings) {
        this.notificationSettings = notificationSettings;
    }

    public Set<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(Set<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }

    public Set<Course> getCoursesCreated() {
        return coursesCreated;
    }

    public void setCoursesCreated(Set<Course> coursesCreated) {
        this.coursesCreated = coursesCreated;
    }

    public Set<Test> getTestsCreated() {
        return testsCreated;
    }

    public void setTestsCreated(Set<Test> testsCreated) {
        this.testsCreated = testsCreated;
    }

    public Set<TestResult> getTestResults() {
        return testResults;
    }

    public void setTestResults(Set<TestResult> testResults) {
        this.testResults = testResults;
    }

    // Helper methods
    public boolean isAccountLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    public boolean isAccountNonExpired() {
        return true; // Account never expires in this implementation
    }

    public boolean isCredentialsNonExpired() {
        return true; // Credentials never expire in this implementation
    }

    public boolean isAccountNonLocked() {
        return !isAccountLocked();
    }

    public void incrementLoginAttempts() {
        if (loginAttempts == null) {
            loginAttempts = 0;
        }
        loginAttempts++;
    }

    public void resetLoginAttempts() {
        loginAttempts = 0;
        lockedUntil = null;
    }

    public void lockAccount(int lockDurationMinutes) {
        lockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
    }

    public void updateLastLogin() {
        lastLogin = LocalDateTime.now();
        resetLoginAttempts();
    }

    public void updateStatistics() {
        totalCoursesEnrolled = enrollments != null ? enrollments.size() : 0;
        totalTestsTaken = testResults != null ? (int) testResults.stream()
                .filter(tr -> "COMPLETED".equals(tr.getStatus()))
                .count() : 0;
        averageScore = testResults != null ? testResults.stream()
                .filter(tr -> "COMPLETED".equals(tr.getStatus()))
                .mapToDouble(TestResult::getScorePercentage)
                .average()
                .orElse(0.0) : 0.0;
    }

    public boolean hasRole(String role) {
        return this.role != null && this.role.equals(role);
    }

    public boolean isInstructor() {
        return hasRole("INSTRUCTOR");
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    public boolean isStudent() {
        return hasRole("STUDENT");
    }
}