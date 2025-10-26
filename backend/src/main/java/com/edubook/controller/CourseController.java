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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/courses")
@CrossOrigin(origins = "http://localhost:3000")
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
            // For admin panel, show all courses (published and unpublished)
            coursePage = courseService.getAllCourses(pageable);
        }

        // Convert courses to simple objects to avoid serialization issues
        List<Map<String, Object>> coursesData = coursePage.getContent().stream()
                .map(this::convertCourseToMap)
                .collect(java.util.stream.Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("courses", coursesData);
        response.put("currentPage", coursePage.getNumber());
        response.put("totalItems", coursePage.getTotalElements());
        response.put("totalPages", coursePage.getTotalPages());
        response.put("pageSize", coursePage.getSize());

        return ResponseEntity.ok(response);
    }

    // Admin endpoint for getting all courses as simple array
    @GetMapping("/admin/all")
    public ResponseEntity<List<Map<String, Object>>> getAllCoursesForAdmin() {
        List<Course> allCourses = courseService.getAllCoursesForAdmin();
        
        List<Map<String, Object>> coursesData = allCourses.stream()
                .map(this::convertCourseToMap)
                .collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(coursesData);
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
    public ResponseEntity<Map<String, Object>> createCourse(@RequestBody Map<String, Object> courseData, Authentication authentication) {
        try {
            User instructor = userService.findByEmail(authentication.getName());
            if (instructor == null) {
                throw new RuntimeException("Instructor not found");
            }

            // Create Course entity from request data
            Course course = new Course();
            course.setTitle((String) courseData.get("title"));
            course.setDescription((String) courseData.get("description"));
            course.setShortDescription((String) courseData.get("shortDescription"));
            course.setImageUrl((String) courseData.get("imageUrl"));
            course.setLevel((String) courseData.get("level"));
            course.setInstructor(instructor);
            
            // Handle price conversion
            Object priceObj = courseData.get("price");
            if (priceObj != null) {
                if (priceObj instanceof Number) {
                    course.setPrice(new java.math.BigDecimal(priceObj.toString()));
                }
            }
            
            // Handle duration conversion
            Object durationObj = courseData.get("duration");
            if (durationObj instanceof Number) {
                course.setDuration(((Number) durationObj).intValue());
            }
            
            // Handle published flag
            Object publishedObj = courseData.get("published");
            if (publishedObj instanceof Boolean) {
                course.setPublished((Boolean) publishedObj);
            } else {
                course.setPublished(false); // Default to unpublished
            }
            
            // Handle categoryId
            Object categoryIdObj = courseData.get("categoryId");
            if (categoryIdObj != null && !categoryIdObj.toString().trim().isEmpty()) {
                Long categoryId = Long.parseLong(categoryIdObj.toString());
                Category category = categoryService.getCategoryById(categoryId)
                        .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));
                course.setCategory(category);
            }

            Course createdCourse = courseService.createCourse(course);
            
            // Create a simple response to avoid serialization issues
            Map<String, Object> response = new HashMap<>();
            response.put("id", createdCourse.getId());
            response.put("title", createdCourse.getTitle());
            response.put("description", createdCourse.getDescription());
            response.put("price", createdCourse.getPrice());
            response.put("duration", createdCourse.getDuration());
            response.put("level", createdCourse.getLevel());
            response.put("published", createdCourse.getPublished());
            response.put("success", true);
            response.put("message", "Course created successfully");
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to create course: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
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
    
    // Helper method to convert Course entity to Map to avoid serialization issues
    private Map<String, Object> convertCourseToMap(Course course) {
        Map<String, Object> courseMap = new HashMap<>();
        courseMap.put("id", course.getId());
        courseMap.put("title", course.getTitle());
        courseMap.put("description", course.getDescription());
        courseMap.put("shortDescription", course.getShortDescription());
        courseMap.put("imageUrl", course.getImageUrl());
        courseMap.put("price", course.getPrice());
        courseMap.put("duration", course.getDuration());
        courseMap.put("level", course.getLevel());
        courseMap.put("published", course.getPublished());
        courseMap.put("ratingAverage", course.getRatingAverage());
        courseMap.put("ratingCount", course.getRatingCount());
        courseMap.put("enrollmentCount", course.getEnrollmentCount());
        courseMap.put("createdAt", course.getCreatedAt());
        courseMap.put("updatedAt", course.getUpdatedAt());
        
        // Add category info safely
        if (course.getCategory() != null) {
            Map<String, Object> categoryMap = new HashMap<>();
            categoryMap.put("id", course.getCategory().getId());
            categoryMap.put("name", course.getCategory().getName());
            courseMap.put("category", categoryMap);
        }
        
        // Add instructor info safely
        if (course.getInstructor() != null) {
            Map<String, Object> instructorMap = new HashMap<>();
            instructorMap.put("id", course.getInstructor().getId());
            instructorMap.put("name", course.getInstructor().getName());
            instructorMap.put("email", course.getInstructor().getEmail());
            courseMap.put("instructor", instructorMap);
        }
        
        return courseMap;
    }
}