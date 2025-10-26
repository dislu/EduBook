package com.edubook.repository;

import com.edubook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    Optional<User> findByVerificationToken(String token);
    
    List<User> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    Optional<User> findByResetPasswordToken(String token);
    
    List<User> findByRole(String role);
    
    List<User> findByEnabledTrue();
    
    List<User> findByEnabledFalse();
    
    List<User> findByEmailVerifiedTrue();
    
    List<User> findByEmailVerifiedFalse();
    
    @Query("SELECT u FROM User u WHERE u.name LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT u FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))")
    List<User> findByEmailContainingIgnoreCase(@Param("email") String email);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.enabled = true")
    List<User> findActiveUsersByRole(@Param("role") String role);
    
    @Query("SELECT u FROM User u WHERE u.lastLogin >= :since")
    List<User> findUsersLoggedInSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT u FROM User u WHERE u.lastLogin IS NULL OR u.lastLogin < :before")
    List<User> findUsersNotLoggedInSince(@Param("before") LocalDateTime before);
    
    @Query("SELECT u FROM User u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil > :now")
    List<User> findLockedUsers(@Param("now") LocalDateTime now);
    
    @Query("SELECT u FROM User u WHERE u.createdAt >= :startDate AND u.createdAt <= :endDate")
    List<User> findUsersRegisteredBetween(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT u FROM User u WHERE u.totalCoursesEnrolled >= :minCourses")
    List<User> findUsersWithMinimumCourses(@Param("minCourses") Integer minCourses);
    
    @Query("SELECT u FROM User u WHERE u.totalTestsTaken >= :minTests")
    List<User> findUsersWithMinimumTests(@Param("minTests") Integer minTests);
    
    @Query("SELECT u FROM User u WHERE u.averageScore >= :minScore")
    List<User> findUsersWithMinimumAverageScore(@Param("minScore") Double minScore);
    
    @Query("SELECT u FROM User u ORDER BY u.totalCoursesEnrolled DESC")
    List<User> findUsersByCoursesEnrolledDesc();
    
    @Query("SELECT u FROM User u ORDER BY u.totalTestsTaken DESC")
    List<User> findUsersByTestsTakenDesc();
    
    @Query("SELECT u FROM User u WHERE u.totalTestsTaken > 0 ORDER BY u.averageScore DESC")
    List<User> findUsersByAverageScoreDesc();
    
    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC")
    List<User> findRecentUsers();
    
    @Query("SELECT u FROM User u ORDER BY u.lastLogin DESC NULLS LAST")
    List<User> findUsersByLastLoginDesc();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    Long countByRole(@Param("role") String role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.enabled = true")
    Long countActiveUsers();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.emailVerified = true")
    Long countVerifiedUsers();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :since")
    Long countUsersRegisteredSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT AVG(u.totalCoursesEnrolled) FROM User u WHERE u.totalCoursesEnrolled > 0")
    Double getAverageCoursesEnrolledPerUser();
    
    @Query("SELECT AVG(u.totalTestsTaken) FROM User u WHERE u.totalTestsTaken > 0")
    Double getAverageTestsTakenPerUser();
    
    @Query("SELECT AVG(u.averageScore) FROM User u WHERE u.averageScore > 0")
    Double getOverallAverageScore();
    
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<User> searchUsers(@Param("keyword") String keyword);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND " +
           "(LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<User> searchUsersByRole(@Param("keyword") String keyword, @Param("role") String role);
}