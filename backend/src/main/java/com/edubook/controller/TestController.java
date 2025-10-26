package com.edubook.controller;

import com.edubook.entity.Test;
import com.edubook.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tests")
@CrossOrigin(origins = "http://localhost:3000")
public class TestController {

    @Autowired
    private TestService testService;

    @GetMapping("/test")
    public Map<String, String> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "EduBook API is running!");
        response.put("status", "success");
        return response;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllTestsForAdmin() {
        List<Test> tests = testService.getAllTests();
        List<Map<String, Object>> testData = tests.stream()
                .map(this::convertTestToMap)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(testData);
    }

    @GetMapping("/tests")
    public ResponseEntity<List<Test>> getAllTests() {
        List<Test> tests = testService.getAllTests();
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/published")
    public ResponseEntity<List<Test>> getPublishedTests() {
        List<Test> tests = testService.getPublishedTests();
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/{id}")
    public ResponseEntity<Test> getTestById(@PathVariable Long id) {
        Optional<Test> test = testService.getTestById(id);
        return test.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/tests/category/{categoryId}")
    public ResponseEntity<List<Test>> getTestsByCategory(@PathVariable Long categoryId) {
        List<Test> tests = testService.getTestsByCategory(categoryId);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/category/{categoryId}/published")
    public ResponseEntity<List<Test>> getPublishedTestsByCategory(@PathVariable Long categoryId) {
        List<Test> tests = testService.getPublishedTestsByCategory(categoryId);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/creator/{userId}")
    public ResponseEntity<List<Test>> getTestsByCreator(@PathVariable Long userId) {
        List<Test> tests = testService.getTestsByCreator(userId);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/difficulty/{difficulty}")
    public ResponseEntity<List<Test>> getTestsByDifficulty(@PathVariable String difficulty) {
        List<Test> tests = testService.getTestsByDifficulty(difficulty);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/search")
    public ResponseEntity<List<Test>> searchTests(@RequestParam String keyword) {
        List<Test> tests = testService.searchTests(keyword);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/search/published")
    public ResponseEntity<List<Test>> searchPublishedTests(@RequestParam String keyword) {
        List<Test> tests = testService.searchPublishedTests(keyword);
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/popular")
    public ResponseEntity<List<Test>> getMostPopularTests() {
        List<Test> tests = testService.getMostPopularTests();
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/recent")
    public ResponseEntity<List<Test>> getRecentTests() {
        List<Test> tests = testService.getRecentTests();
        return ResponseEntity.ok(tests);
    }

    @GetMapping("/tests/top-scored")
    public ResponseEntity<List<Test>> getTestsByAverageScore() {
        List<Test> tests = testService.getTestsByAverageScore();
        return ResponseEntity.ok(tests);
    }

    @PostMapping("/tests")
    public ResponseEntity<Test> createTest(@RequestBody Test test) {
        try {
            Test savedTest = testService.createTest(test);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedTest);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/tests/{id}")
    public ResponseEntity<Test> updateTest(@PathVariable Long id, @RequestBody Test test) {
        try {
            Test updatedTest = testService.updateTest(id, test);
            return ResponseEntity.ok(updatedTest);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/tests/{id}")
    public ResponseEntity<Void> deleteTest(@PathVariable Long id) {
        if (testService.existsById(id)) {
            testService.deleteTest(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/tests/{testId}/questions/{questionId}")
    public ResponseEntity<Test> addQuestionToTest(@PathVariable Long testId, @PathVariable Long questionId) {
        try {
            Test test = testService.addQuestionToTest(testId, questionId);
            return ResponseEntity.ok(test);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/tests/{testId}/questions/{questionId}")
    public ResponseEntity<Test> removeQuestionFromTest(@PathVariable Long testId, @PathVariable Long questionId) {
        try {
            Test test = testService.removeQuestionFromTest(testId, questionId);
            return ResponseEntity.ok(test);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tests/{id}/publish")
    public ResponseEntity<Test> publishTest(@PathVariable Long id) {
        try {
            Test test = testService.publishTest(id);
            return ResponseEntity.ok(test);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tests/{id}/unpublish")
    public ResponseEntity<Test> unpublishTest(@PathVariable Long id) {
        try {
            Test test = testService.unpublishTest(id);
            return ResponseEntity.ok(test);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tests/{id}/statistics")
    public ResponseEntity<Test> updateTestStatistics(@PathVariable Long id) {
        try {
            Test test = testService.updateTestStatistics(id);
            return ResponseEntity.ok(test);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/tests/count/category/{categoryId}")
    public ResponseEntity<Long> getTestCountByCategory(@PathVariable Long categoryId) {
        Long count = testService.getTestCountByCategory(categoryId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/tests/count/creator/{userId}")
    public ResponseEntity<Long> getTestCountByCreator(@PathVariable Long userId) {
        Long count = testService.getTestCountByCreator(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/tests/count/published")
    public ResponseEntity<Long> getPublishedTestCount() {
        Long count = testService.getPublishedTestCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/tests/difficulties/published")
    public ResponseEntity<List<String>> getAllPublishedDifficulties() {
        List<String> difficulties = testService.getAllPublishedDifficulties();
        return ResponseEntity.ok(difficulties);
    }
    
    // Helper method to convert Test entity to Map to avoid serialization issues
    private Map<String, Object> convertTestToMap(Test test) {
        Map<String, Object> testMap = new HashMap<>();
        testMap.put("id", test.getId());
        testMap.put("title", test.getTitle());
        testMap.put("description", test.getDescription());
        testMap.put("instructions", test.getInstructions());
        testMap.put("timeLimit", test.getTimeLimit());
        testMap.put("totalMarks", test.getTotalMarks());
        testMap.put("passingMarks", test.getPassingMarks());
        testMap.put("difficulty", test.getDifficulty());
        testMap.put("published", test.getPublished());
        testMap.put("attemptCount", test.getAttemptCount());
        testMap.put("averageScore", test.getAverageScore());
        testMap.put("createdAt", test.getCreatedAt());
        testMap.put("updatedAt", test.getUpdatedAt());
        
        // Add category info safely
        if (test.getCategory() != null) {
            Map<String, Object> categoryMap = new HashMap<>();
            categoryMap.put("id", test.getCategory().getId());
            categoryMap.put("name", test.getCategory().getName());
            testMap.put("category", categoryMap);
        }
        
        // Add creator info safely
        if (test.getCreatedBy() != null) {
            Map<String, Object> creatorMap = new HashMap<>();
            creatorMap.put("id", test.getCreatedBy().getId());
            creatorMap.put("name", test.getCreatedBy().getName());
            testMap.put("createdBy", creatorMap);
        }
        
        return testMap;
    }
}