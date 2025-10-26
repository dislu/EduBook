package com.edubook.repository;

import com.edubook.entity.Question;
import com.edubook.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByCategory(Category category);
    
    List<Question> findByCategoryId(Long categoryId);
    
    List<Question> findByDifficulty(String difficulty);
    
    @Query("SELECT q FROM Question q WHERE q.questionType = :type")
    List<Question> findByQuestionType(@Param("type") String questionType);
    
    @Query("SELECT q FROM Question q WHERE q.category.id = :categoryId AND q.difficulty = :difficulty")
    List<Question> findByCategoryAndDifficulty(@Param("categoryId") Long categoryId, 
                                               @Param("difficulty") String difficulty);
    
    @Query("SELECT q FROM Question q WHERE LOWER(q.questionText) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Question> findByQuestionTextContainingIgnoreCase(@Param("keyword") String keyword);
    
    @Query(value = "SELECT * FROM questions q WHERE q.category_id = :categoryId ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomQuestionsByCategory(@Param("categoryId") Long categoryId, 
                                                 @Param("limit") int limit);
    
    @Query(value = "SELECT * FROM questions q WHERE q.difficulty = :difficulty ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<Question> findRandomQuestionsByDifficulty(@Param("difficulty") String difficulty, 
                                                   @Param("limit") int limit);
    
    @Query("SELECT COUNT(q) FROM Question q WHERE q.category.id = :categoryId")
    Long countByCategory(@Param("categoryId") Long categoryId);
    
    @Query("SELECT COUNT(q) FROM Question q WHERE q.difficulty = :difficulty")
    Long countByDifficulty(@Param("difficulty") String difficulty);
    
    @Query("SELECT DISTINCT q.difficulty FROM Question q")
    List<String> findAllDifficulties();
    
    @Query("SELECT DISTINCT q.questionType FROM Question q")
    List<String> findAllQuestionTypes();
}