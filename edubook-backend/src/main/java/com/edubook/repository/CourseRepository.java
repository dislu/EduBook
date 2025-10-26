package com.edubook.repository;

import com.edubook.entity.Course;
import com.edubook.entity.Category;
import com.edubook.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    List<Course> findByCategory(Category category);
    
    List<Course> findByInstructor(User instructor);
    
    List<Course> findByPublishedTrue();
    
    Page<Course> findByPublishedTrue(Pageable pageable);
    
    Page<Course> findByCategoryAndPublishedTrue(Category category, Pageable pageable);
    
    @Query("SELECT c FROM Course c WHERE c.published = true AND " +
           "(LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Course> findByKeywordAndPublishedTrue(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT c FROM Course c WHERE c.category.id = :categoryId AND c.published = true")
    Page<Course> findByCategoryIdAndPublishedTrue(@Param("categoryId") Long categoryId, Pageable pageable);
    
    List<Course> findTop5ByOrderByRatingAverageDesc();
    
    List<Course> findTop5ByOrderByEnrollmentCountDesc();
    
    @Query("SELECT cat.name, COUNT(c) FROM Course c JOIN c.category cat WHERE c.published = true GROUP BY cat.id, cat.name ORDER BY COUNT(c) DESC")
    List<Object[]> findCategoryDistribution();
}