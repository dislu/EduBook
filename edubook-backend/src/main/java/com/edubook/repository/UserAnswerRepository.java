package com.edubook.repository;

import com.edubook.entity.UserAnswer;
import com.edubook.entity.TestResult;
import com.edubook.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {

    List<UserAnswer> findByTestResult(TestResult testResult);
    
    List<UserAnswer> findByTestResultId(Long testResultId);
    
    List<UserAnswer> findByQuestion(Question question);
    
    List<UserAnswer> findByQuestionId(Long questionId);
    
    Optional<UserAnswer> findByTestResultAndQuestion(TestResult testResult, Question question);
    
    @Query("SELECT ua FROM UserAnswer ua WHERE ua.testResult.id = :testResultId AND ua.question.id = :questionId")
    Optional<UserAnswer> findByTestResultIdAndQuestionId(@Param("testResultId") Long testResultId, 
                                                         @Param("questionId") Long questionId);
    
    @Query("SELECT ua FROM UserAnswer ua WHERE ua.testResult.id = :testResultId AND ua.isCorrect = true")
    List<UserAnswer> findCorrectAnswersByTestResult(@Param("testResultId") Long testResultId);
    
    @Query("SELECT ua FROM UserAnswer ua WHERE ua.testResult.id = :testResultId AND ua.isCorrect = false")
    List<UserAnswer> findIncorrectAnswersByTestResult(@Param("testResultId") Long testResultId);
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.testResult.id = :testResultId AND ua.isCorrect = true")
    Long countCorrectAnswersByTestResult(@Param("testResultId") Long testResultId);
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.testResult.id = :testResultId AND ua.isCorrect = false")
    Long countIncorrectAnswersByTestResult(@Param("testResultId") Long testResultId);
    
    @Query("SELECT SUM(ua.pointsEarned) FROM UserAnswer ua WHERE ua.testResult.id = :testResultId")
    Integer calculateTotalScoreByTestResult(@Param("testResultId") Long testResultId);
    
    @Query("SELECT AVG(ua.timeSpent) FROM UserAnswer ua WHERE ua.testResult.id = :testResultId AND ua.timeSpent IS NOT NULL")
    Double findAverageTimeSpentByTestResult(@Param("testResultId") Long testResultId);
    
    @Query("SELECT ua FROM UserAnswer ua WHERE ua.question.id = :questionId AND ua.isCorrect = true")
    List<UserAnswer> findCorrectAnswersByQuestion(@Param("questionId") Long questionId);
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.question.id = :questionId")
    Long countAnswersByQuestion(@Param("questionId") Long questionId);
    
    @Query("SELECT COUNT(ua) FROM UserAnswer ua WHERE ua.question.id = :questionId AND ua.isCorrect = true")
    Long countCorrectAnswersByQuestion(@Param("questionId") Long questionId);
    
    @Query("SELECT (COUNT(ua) * 100.0) / " +
           "(SELECT COUNT(tr) FROM TestResult tr WHERE tr.test IN " +
           "(SELECT t FROM Test t JOIN t.questions q WHERE q.id = :questionId) AND tr.status = 'COMPLETED') " +
           "FROM UserAnswer ua WHERE ua.question.id = :questionId AND ua.isCorrect = true")
    Double calculateQuestionSuccessRate(@Param("questionId") Long questionId);
}