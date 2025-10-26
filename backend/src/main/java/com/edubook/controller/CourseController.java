package com.edubook.controller;

import com.edubook.entity.Course;
import com.edubook.entity.Category;
import com.edubook.entity.User;
import com.edubook.entity.Enrollment;
import com.edubook.service.CourseService;
import com.edubook.service.CategoryService;
import com.edubook.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCourses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : 
                   Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Course> coursePage;

        if (search != null && !search.trim().isEmpty()) {
            coursePage = courseService.searchCourses(search.trim(), pageable);
        } else if (categoryId != null) {
            coursePage = courseService.getCoursesByCategory(categoryId, pageable);
        } else {
            coursePage = courseService.getAllPublishedCourses(pageable);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("courses", coursePage.getContent());
        response.put("currentPage", coursePage.getNumber());
        response.put("totalItems", coursePage.getTotalElements());
        response.put("totalPages", coursePage.getTotalPages());
        response.put("pageSize", coursePage.getSize());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
        return ResponseEntity.ok(course);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> getCoursesByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Course> coursePage = courseService.getCoursesByCategory(categoryId, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("courses", coursePage.getContent());
        response.put("currentPage", coursePage.getNumber());
        response.put("totalItems", coursePage.getTotalElements());
        response.put("totalPages", coursePage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/featured")
    public ResponseEntity<Map<String, Object>> getFeaturedCourses() {
        List<Course> topRated = courseService.getTopRatedCourses();
        List<Course> popular = courseService.getPopularCourses();

        Map<String, Object> response = new HashMap<>();
        response.put("topRated", topRated);
        response.put("popular", popular);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<Map<String, String>> enrollInCourse(
            @PathVariable Long id, 
            Authentication authentication) {
        
        try {
            User user = userService.findByEmail(authentication.getName());
            if (user == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not found");
                return ResponseEntity.badRequest().body(error);
            }

            courseService.enrollUserInCourse(user, id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Successfully enrolled in course");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}/enroll")
    public ResponseEntity<Map<String, String>> unenrollFromCourse(
            @PathVariable Long id, 
            Authentication authentication) {
        
        try {
            User user = userService.findByEmail(authentication.getName());
            if (user == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not found");
                return ResponseEntity.badRequest().body(error);
            }

            courseService.unenrollUserFromCourse(user, id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Successfully unenrolled from course");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{id}/enrollment-status")
    public ResponseEntity<Map<String, Boolean>> getEnrollmentStatus(
            @PathVariable Long id, 
            Authentication authentication) {
        
        User user = userService.findByEmail(authentication.getName());
        boolean isEnrolled = user != null && courseService.isUserEnrolled(user, id);
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("enrolled", isEnrolled);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course, Authentication authentication) {
        try {
            User instructor = userService.findByEmail(authentication.getName());
            if (instructor == null) {
                throw new RuntimeException("Instructor not found");
            }

            course.setInstructor(instructor);
            Course createdCourse = courseService.createCourse(course);
            return ResponseEntity.ok(createdCourse);

        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to create course: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestBody Course courseDetails, Authentication authentication) {
        try {
            User instructor = userService.findByEmail(authentication.getName());
            Course existingCourse = courseService.getCourseById(id)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            // Check if user is the instructor of this course
            if (!existingCourse.getInstructor().getId().equals(instructor.getId())) {
                throw new RuntimeException("You are not authorized to update this course");
            }

            Course updatedCourse = courseService.updateCourse(id, courseDetails);
            return ResponseEntity.ok(updatedCourse);

        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to update course: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCourse(@PathVariable Long id, Authentication authentication) {
        try {
            User instructor = userService.findByEmail(authentication.getName());
            Course existingCourse = courseService.getCourseById(id)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            // Check if user is the instructor of this course
            if (!existingCourse.getInstructor().getId().equals(instructor.getId())) {
                throw new RuntimeException("You are not authorized to delete this course");
            }

            courseService.deleteCourse(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Course deleted successfully");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to delete course: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}