package com.edubook.repository;

import com.edubook.entity.TestResult;
import com.edubook.entity.Test;
import com.edubook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByUser(User user);
    
    List<TestResult> findByUserId(Long userId);
    
    List<TestResult> findByTest(Test test);
    
    List<TestResult> findByTestId(Long testId);
    
    Optional<TestResult> findByTestAndUser(Test test, User user);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.test.id = :testId AND tr.user.id = :userId")
    Optional<TestResult> findByTestIdAndUserId(@Param("testId") Long testId, @Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.user.id = :userId AND tr.status = 'IN_PROGRESS'")
    List<TestResult> findInProgressTestsByUser(@Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.user.id = :userId AND tr.status = 'COMPLETED'")
    List<TestResult> findCompletedTestsByUser(@Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.user.id = :userId ORDER BY tr.scorePercentage DESC")
    List<TestResult> findUserResultsOrderByScore(@Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.user.id = :userId ORDER BY tr.createdAt DESC")
    List<TestResult> findRecentTestResults(@Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.test.id = :testId ORDER BY tr.scorePercentage DESC")
    List<TestResult> findTestResultsOrderByScore(@Param("testId") Long testId);
    
    @Query("SELECT AVG(tr.scorePercentage) FROM TestResult tr WHERE tr.test.id = :testId AND tr.status = 'COMPLETED'")
    Double findAverageScoreByTest(@Param("testId") Long testId);
    
    @Query("SELECT MAX(tr.scorePercentage) FROM TestResult tr WHERE tr.test.id = :testId AND tr.status = 'COMPLETED'")
    Double findMaxScoreByTest(@Param("testId") Long testId);
    
    @Query("SELECT COUNT(tr) FROM TestResult tr WHERE tr.test.id = :testId AND tr.status = 'COMPLETED'")
    Long countCompletedAttemptsByTest(@Param("testId") Long testId);
    
    @Query("SELECT COUNT(tr) FROM TestResult tr WHERE tr.user.id = :userId AND tr.status = 'COMPLETED'")
    Long countCompletedTestsByUser(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(tr) FROM TestResult tr WHERE tr.user.id = :userId AND tr.passed = true")
    Long countPassedTestsByUser(@Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.scorePercentage >= :minScore AND tr.status = 'COMPLETED'")
    List<TestResult> findByMinimumScore(@Param("minScore") Double minScore);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.createdAt BETWEEN :startDate AND :endDate")
    List<TestResult> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                     @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT AVG(tr.scorePercentage) FROM TestResult tr WHERE tr.user.id = :userId AND tr.status = 'COMPLETED'")
    Double findAverageScoreByUser(@Param("userId") Long userId);
    
    @Query("SELECT tr FROM TestResult tr WHERE tr.test.category.id = :categoryId AND tr.user.id = :userId")
    List<TestResult> findUserResultsByCategory(@Param("userId") Long userId, @Param("categoryId") Long categoryId);
    
    @Query("SELECT t.title, AVG(tr.scorePercentage), COUNT(tr) FROM TestResult tr JOIN tr.test t WHERE tr.status = 'COMPLETED' GROUP BY t.id, t.title ORDER BY COUNT(tr) DESC")
    List<Object[]> findTestPerformanceData();
}