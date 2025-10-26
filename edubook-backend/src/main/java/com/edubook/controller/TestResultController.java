package com.edubook.controller;

import com.edubook.entity.TestResult;
import com.edubook.entity.UserAnswer;
import com.edubook.service.TestResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/test-results")
@CrossOrigin(origins = "*")
public class TestResultController {

    @Autowired
    private TestResultService testResultService;

    @GetMapping
    public ResponseEntity<List<TestResult>> getAllTestResults() {
        List<TestResult> results = testResultService.getAllTestResults();
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestResult> getTestResultById(@PathVariable Long id) {
        Optional<TestResult> result = testResultService.getTestResultById(id);
        return result.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TestResult>> getTestResultsByUser(@PathVariable Long userId) {
        List<TestResult> results = testResultService.getTestResultsByUser(userId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/test/{testId}")
    public ResponseEntity<List<TestResult>> getTestResultsByTest(@PathVariable Long testId) {
        List<TestResult> results = testResultService.getTestResultsByTest(testId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/test/{testId}/user/{userId}")
    public ResponseEntity<TestResult> getTestResultByTestAndUser(
            @PathVariable Long testId, 
            @PathVariable Long userId) {
        Optional<TestResult> result = testResultService.getTestResultByTestAndUser(testId, userId);
        return result.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}/in-progress")
    public ResponseEntity<List<TestResult>> getInProgressTestsByUser(@PathVariable Long userId) {
        List<TestResult> results = testResultService.getInProgressTestsByUser(userId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/user/{userId}/completed")
    public ResponseEntity<List<TestResult>> getCompletedTestsByUser(@PathVariable Long userId) {
        List<TestResult> results = testResultService.getCompletedTestsByUser(userId);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/start")
    public ResponseEntity<TestResult> startTest(@RequestParam Long testId, @RequestParam Long userId) {
        try {
            TestResult result = testResultService.startTest(testId, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/{testResultId}/submit-answer")
    public ResponseEntity<TestResult> submitAnswer(
            @PathVariable Long testResultId,
            @RequestParam Long questionId,
            @RequestParam String selectedOption) {
        try {
            TestResult result = testResultService.submitAnswer(testResultId, questionId, selectedOption);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{testResultId}/finish")
    public ResponseEntity<TestResult> finishTest(@PathVariable Long testResultId) {
        try {
            TestResult result = testResultService.finishTest(testResultId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{testResultId}/abandon")
    public ResponseEntity<TestResult> abandonTest(@PathVariable Long testResultId) {
        try {
            TestResult result = testResultService.abandonTest(testResultId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{testResultId}/answers")
    public ResponseEntity<List<UserAnswer>> getTestResultAnswers(@PathVariable Long testResultId) {
        List<UserAnswer> answers = testResultService.getTestResultAnswers(testResultId);
        return ResponseEntity.ok(answers);
    }

    @GetMapping("/user/{userId}/ordered-by-score")
    public ResponseEntity<List<TestResult>> getUserResultsOrderByScore(@PathVariable Long userId) {
        List<TestResult> results = testResultService.getUserResultsOrderByScore(userId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<List<TestResult>> getRecentTestResults(@PathVariable Long userId) {
        List<TestResult> results = testResultService.getRecentTestResults(userId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/test/{testId}/ordered-by-score")
    public ResponseEntity<List<TestResult>> getTestResultsOrderByScore(@PathVariable Long testId) {
        List<TestResult> results = testResultService.getTestResultsOrderByScore(testId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/test/{testId}/average-score")
    public ResponseEntity<Double> getAverageScoreByTest(@PathVariable Long testId) {
        Double averageScore = testResultService.getAverageScoreByTest(testId);
        return ResponseEntity.ok(averageScore);
    }

    @GetMapping("/test/{testId}/max-score")
    public ResponseEntity<Double> getMaxScoreByTest(@PathVariable Long testId) {
        Double maxScore = testResultService.getMaxScoreByTest(testId);
        return ResponseEntity.ok(maxScore);
    }

    @GetMapping("/test/{testId}/attempts-count")
    public ResponseEntity<Long> getCompletedAttemptsCountByTest(@PathVariable Long testId) {
        Long count = testResultService.getCompletedAttemptsCountByTest(testId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/user/{userId}/completed-count")
    public ResponseEntity<Long> getCompletedTestsCountByUser(@PathVariable Long userId) {
        Long count = testResultService.getCompletedTestsCountByUser(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/user/{userId}/passed-count")
    public ResponseEntity<Long> getPassedTestsCountByUser(@PathVariable Long userId) {
        Long count = testResultService.getPassedTestsCountByUser(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/user/{userId}/average-score")
    public ResponseEntity<Double> getAverageScoreByUser(@PathVariable Long userId) {
        Double averageScore = testResultService.getAverageScoreByUser(userId);
        return ResponseEntity.ok(averageScore);
    }

    @GetMapping("/user/{userId}/category/{categoryId}")
    public ResponseEntity<List<TestResult>> getUserResultsByCategory(
            @PathVariable Long userId, 
            @PathVariable Long categoryId) {
        List<TestResult> results = testResultService.getUserResultsByCategory(userId, categoryId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/minimum-score/{minScore}")
    public ResponseEntity<List<TestResult>> getResultsByMinimumScore(@PathVariable Double minScore) {
        List<TestResult> results = testResultService.getResultsByMinimumScore(minScore);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/{testResultId}/recalculate")
    public ResponseEntity<TestResult> recalculateScore(@PathVariable Long testResultId) {
        try {
            TestResult result = testResultService.recalculateScore(testResultId);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestResult(@PathVariable Long id) {
        if (testResultService.existsById(id)) {
            testResultService.deleteTestResult(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}