package com.edubook.repository;

import com.edubook.entity.Enrollment;
import com.edubook.entity.Course;
import com.edubook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    
    List<Enrollment> findByUser(User user);
    
    List<Enrollment> findByCourse(Course course);
    
    Optional<Enrollment> findByUserAndCourse(User user, Course course);
    
    @Query("SELECT c.title, COUNT(e) FROM Enrollment e JOIN e.course c GROUP BY c.id, c.title ORDER BY COUNT(e) DESC")
    List<Object[]> findTopCoursesByEnrollmentCount();
    
    boolean existsByUserAndCourse(User user, Course course);
    
    List<Enrollment> findByUserAndCompletedTrue(User user);
    
    long countByCourse(Course course);
    
    long countByUserAndCompletedTrue(User user);
}