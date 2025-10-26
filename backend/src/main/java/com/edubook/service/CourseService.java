package com.edubook.service;

import com.edubook.entity.Course;
import com.edubook.entity.Category;
import com.edubook.entity.User;
import com.edubook.entity.Enrollment;
import com.edubook.repository.CourseRepository;
import com.edubook.repository.CategoryRepository;
import com.edubook.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public Page<Course> getAllPublishedCourses(Pageable pageable) {
        return courseRepository.findByPublishedTrue(pageable);
    }
    
    public Page<Course> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }
    
    public List<Course> getAllCoursesForAdmin() {
        return courseRepository.findAll();
    }

    public Page<Course> getCoursesByCategory(Long categoryId, Pageable pageable) {
        return courseRepository.findByCategoryIdAndPublishedTrue(categoryId, pageable);
    }

    public Page<Course> searchCourses(String keyword, Pageable pageable) {
        return courseRepository.findByKeywordAndPublishedTrue(keyword, pageable);
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public List<Course> getTopRatedCourses() {
        return courseRepository.findTop5ByOrderByRatingAverageDesc();
    }

    public List<Course> getPopularCourses() {
        return courseRepository.findTop5ByOrderByEnrollmentCountDesc();
    }

    public List<Course> getCoursesByInstructor(User instructor) {
        return courseRepository.findByInstructor(instructor);
    }

    public Course createCourse(Course course) {
        // Validate category exists
        if (course.getCategory() != null && course.getCategory().getId() != null) {
            Category category = categoryRepository.findById(course.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + course.getCategory().getId()));
            course.setCategory(category);
        }

        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, Course courseDetails) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        course.setTitle(courseDetails.getTitle());
        course.setDescription(courseDetails.getDescription());
        course.setShortDescription(courseDetails.getShortDescription());
        course.setImageUrl(courseDetails.getImageUrl());
        course.setPrice(courseDetails.getPrice());
        course.setDuration(courseDetails.getDuration());
        course.setLevel(courseDetails.getLevel());
        course.setPublished(courseDetails.getPublished());

        if (courseDetails.getCategory() != null && courseDetails.getCategory().getId() != null) {
            Category category = categoryRepository.findById(courseDetails.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + courseDetails.getCategory().getId()));
            course.setCategory(category);
        }

        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
        
        courseRepository.delete(course);
    }

    public Enrollment enrollUserInCourse(User user, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        // Check if user is already enrolled
        if (enrollmentRepository.existsByUserAndCourse(user, course)) {
            throw new RuntimeException("User is already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment(user, course);
        enrollment = enrollmentRepository.save(enrollment);

        // Update course enrollment count
        course.setEnrollmentCount(course.getEnrollmentCount() + 1);
        courseRepository.save(course);

        return enrollment;
    }

    public void unenrollUserFromCourse(User user, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));

        Enrollment enrollment = enrollmentRepository.findByUserAndCourse(user, course)
                .orElseThrow(() -> new RuntimeException("User is not enrolled in this course"));

        enrollmentRepository.delete(enrollment);

        // Update course enrollment count
        course.setEnrollmentCount(Math.max(0, course.getEnrollmentCount() - 1));
        courseRepository.save(course);
    }

    public boolean isUserEnrolled(User user, Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) return false;
        
        return enrollmentRepository.existsByUserAndCourse(user, course);
    }

    public List<Enrollment> getUserEnrollments(User user) {
        return enrollmentRepository.findByUser(user);
    }
}