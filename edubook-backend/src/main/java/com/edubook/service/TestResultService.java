package com.edubook.service;

import com.edubook.entity.TestResult;
import com.edubook.entity.UserAnswer;
import com.edubook.entity.Test;
import com.edubook.entity.User;
import com.edubook.entity.Question;
import com.edubook.repository.TestResultRepository;
import com.edubook.repository.UserAnswerRepository;
import com.edubook.repository.TestRepository;
import com.edubook.repository.UserRepository;
import com.edubook.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TestResultService {

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private UserAnswerRepository userAnswerRepository;

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QuestionRepository questionRepository;

    public List<TestResult> getAllTestResults() {
        return testResultRepository.findAll();
    }

    public Optional<TestResult> getTestResultById(Long id) {
        return testResultRepository.findById(id);
    }

    public List<TestResult> getTestResultsByUser(Long userId) {
        return testResultRepository.findByUserId(userId);
    }

    public List<TestResult> getTestResultsByTest(Long testId) {
        return testResultRepository.findByTestId(testId);
    }

    public Optional<TestResult> getTestResultByTestAndUser(Long testId, Long userId) {
        return testResultRepository.findByTestIdAndUserId(testId, userId);
    }

    public List<TestResult> getInProgressTestsByUser(Long userId) {
        return testResultRepository.findInProgressTestsByUser(userId);
    }

    public List<TestResult> getCompletedTestsByUser(Long userId) {
        return testResultRepository.findCompletedTestsByUser(userId);
    }

    public TestResult startTest(Long testId, Long userId) {
        Optional<Test> testOpt = testRepository.findById(testId);
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (!testOpt.isPresent() || !userOpt.isPresent()) {
            throw new RuntimeException("Test or User not found");
        }

        Test test = testOpt.get();
        User user = userOpt.get();

        // Check if user already has a test in progress
        Optional<TestResult> existingResult = testResultRepository.findByTestIdAndUserId(testId, userId);
        if (existingResult.isPresent() && "IN_PROGRESS".equals(existingResult.get().getStatus())) {
            return existingResult.get();
        }

        // Create new test result
        TestResult testResult = new TestResult(test, user);
        return testResultRepository.save(testResult);
    }

    public TestResult submitAnswer(Long testResultId, Long questionId, String selectedOption) {
        Optional<TestResult> testResultOpt = testResultRepository.findById(testResultId);
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        
        if (!testResultOpt.isPresent() || !questionOpt.isPresent()) {
            throw new RuntimeException("TestResult or Question not found");
        }

        TestResult testResult = testResultOpt.get();
        Question question = questionOpt.get();

        // Check if answer already exists for this question
        Optional<UserAnswer> existingAnswer = userAnswerRepository
                .findByTestResultAndQuestion(testResult, question);

        UserAnswer userAnswer;
        if (existingAnswer.isPresent()) {
            // Update existing answer
            userAnswer = existingAnswer.get();
            userAnswer.setSelectedOption(selectedOption);
        } else {
            // Create new answer
            userAnswer = new UserAnswer(testResult, question, selectedOption);
        }

        userAnswerRepository.save(userAnswer);
        return testResult;
    }

    public TestResult finishTest(Long testResultId) {
        return testResultRepository.findById(testResultId)
                .map(testResult -> {
                    testResult.finishTest();
                    TestResult savedResult = testResultRepository.save(testResult);
                    
                    // Update test statistics
                    Test test = testResult.getTest();
                    test.updateStatistics();
                    testRepository.save(test);
                    
                    return savedResult;
                })
                .orElseThrow(() -> new RuntimeException("TestResult not found with id: " + testResultId));
    }

    public TestResult abandonTest(Long testResultId) {
        return testResultRepository.findById(testResultId)
                .map(testResult -> {
                    testResult.setStatus("ABANDONED");
                    testResult.setEndTime(LocalDateTime.now());
                    return testResultRepository.save(testResult);
                })
                .orElseThrow(() -> new RuntimeException("TestResult not found with id: " + testResultId));
    }

    public List<UserAnswer> getTestResultAnswers(Long testResultId) {
        return userAnswerRepository.findByTestResultId(testResultId);
    }

    public List<TestResult> getUserResultsOrderByScore(Long userId) {
        return testResultRepository.findUserResultsOrderByScore(userId);
    }

    public List<TestResult> getRecentTestResults(Long userId) {
        return testResultRepository.findRecentTestResults(userId);
    }

    public List<TestResult> getTestResultsOrderByScore(Long testId) {
        return testResultRepository.findTestResultsOrderByScore(testId);
    }

    public Double getAverageScoreByTest(Long testId) {
        return testResultRepository.findAverageScoreByTest(testId);
    }

    public Double getMaxScoreByTest(Long testId) {
        return testResultRepository.findMaxScoreByTest(testId);
    }

    public Long getCompletedAttemptsCountByTest(Long testId) {
        return testResultRepository.countCompletedAttemptsByTest(testId);
    }

    public Long getCompletedTestsCountByUser(Long userId) {
        return testResultRepository.countCompletedTestsByUser(userId);
    }

    public Long getPassedTestsCountByUser(Long userId) {
        return testResultRepository.countPassedTestsByUser(userId);
    }

    public Double getAverageScoreByUser(Long userId) {
        return testResultRepository.findAverageScoreByUser(userId);
    }

    public List<TestResult> getUserResultsByCategory(Long userId, Long categoryId) {
        return testResultRepository.findUserResultsByCategory(userId, categoryId);
    }

    public List<TestResult> getResultsByMinimumScore(Double minScore) {
        return testResultRepository.findByMinimumScore(minScore);
    }

    public List<TestResult> getResultsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return testResultRepository.findByDateRange(startDate, endDate);
    }

    public void deleteTestResult(Long id) {
        testResultRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return testResultRepository.existsById(id);
    }

    public TestResult recalculateScore(Long testResultId) {
        return testResultRepository.findById(testResultId)
                .map(testResult -> {
                    testResult.calculateScore();
                    return testResultRepository.save(testResult);
                })
                .orElseThrow(() -> new RuntimeException("TestResult not found with id: " + testResultId));
    }
}