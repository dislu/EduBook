package com.edubook.repository;

import com.edubook.entity.Test;
import com.edubook.entity.Category;
import com.edubook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {

    List<Test> findByCategory(Category category);
    
    List<Test> findByCategoryId(Long categoryId);
    
    List<Test> findByCreatedBy(User user);
    
    List<Test> findByCreatedById(Long userId);
    
    List<Test> findByPublishedTrue();
    
    List<Test> findByDifficulty(String difficulty);
    
    @Query("SELECT t FROM Test t WHERE t.published = true AND t.category.id = :categoryId")
    List<Test> findPublishedTestsByCategory(@Param("categoryId") Long categoryId);
    
    @Query("SELECT t FROM Test t WHERE t.published = true AND t.difficulty = :difficulty")
    List<Test> findPublishedTestsByDifficulty(@Param("difficulty") String difficulty);
    
    @Query("SELECT t FROM Test t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Test> findByTitleOrDescriptionContainingIgnoreCase(@Param("keyword") String keyword);
    
    @Query("SELECT t FROM Test t WHERE t.published = true AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Test> findPublishedTestsByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT t FROM Test t WHERE t.timeLimit <= :maxTime")
    List<Test> findByMaxTimeLimit(@Param("maxTime") Integer maxTime);
    
    @Query("SELECT t FROM Test t WHERE t.totalMarks >= :minMarks AND t.totalMarks <= :maxMarks")
    List<Test> findByMarksRange(@Param("minMarks") Integer minMarks, @Param("maxMarks") Integer maxMarks);
    
    @Query("SELECT t FROM Test t WHERE t.published = true ORDER BY t.attemptCount DESC")
    List<Test> findMostPopularTests();
    
    @Query("SELECT t FROM Test t WHERE t.published = true ORDER BY t.averageScore DESC")
    List<Test> findTestsByAverageScore();
    
    @Query("SELECT t FROM Test t WHERE t.published = true ORDER BY t.createdAt DESC")
    List<Test> findRecentTests();
    
    @Query("SELECT COUNT(t) FROM Test t WHERE t.category.id = :categoryId")
    Long countByCategory(@Param("categoryId") Long categoryId);
    
    @Query("SELECT COUNT(t) FROM Test t WHERE t.createdBy.id = :userId")
    Long countByCreator(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM Test t WHERE t.published = true")
    Long countPublishedTests();
    
    @Query("SELECT DISTINCT t.difficulty FROM Test t WHERE t.published = true")
    List<String> findAllPublishedDifficulties();
}