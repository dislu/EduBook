package com.edubook.service;

import com.edubook.entity.Test;
import com.edubook.entity.Question;
import com.edubook.entity.Category;
import com.edubook.entity.User;
import com.edubook.repository.TestRepository;
import com.edubook.repository.QuestionRepository;
import com.edubook.repository.CategoryRepository;
import com.edubook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TestService {

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Test> getAllTests() {
        return testRepository.findAll();
    }

    public List<Test> getPublishedTests() {
        return testRepository.findByPublishedTrue();
    }

    public Optional<Test> getTestById(Long id) {
        return testRepository.findById(id);
    }

    public List<Test> getTestsByCategory(Long categoryId) {
        return testRepository.findByCategoryId(categoryId);
    }

    public List<Test> getPublishedTestsByCategory(Long categoryId) {
        return testRepository.findPublishedTestsByCategory(categoryId);
    }

    public List<Test> getTestsByCreator(Long userId) {
        return testRepository.findByCreatedById(userId);
    }

    public List<Test> getTestsByDifficulty(String difficulty) {
        return testRepository.findByDifficulty(difficulty);
    }

    public List<Test> searchTests(String keyword) {
        return testRepository.findByTitleOrDescriptionContainingIgnoreCase(keyword);
    }

    public List<Test> searchPublishedTests(String keyword) {
        return testRepository.findPublishedTestsByKeyword(keyword);
    }

    public Test createTest(Test test) {
        // Set category if provided
        if (test.getCategory() != null && test.getCategory().getId() != null) {
            Optional<Category> category = categoryRepository.findById(test.getCategory().getId());
            category.ifPresent(test::setCategory);
        }

        // Set creator if provided
        if (test.getCreatedBy() != null && test.getCreatedBy().getId() != null) {
            Optional<User> creator = userRepository.findById(test.getCreatedBy().getId());
            creator.ifPresent(test::setCreatedBy);
        }

        // Set default values
        if (test.getDifficulty() == null) {
            test.setDifficulty("MEDIUM");
        }
        if (test.getPublished() == null) {
            test.setPublished(false);
        }
        if (test.getAttemptCount() == null) {
            test.getAttemptCount();
        }
        if (test.getAverageScore() == null) {
            test.setAverageScore(0.0);
        }

        return testRepository.save(test);
    }

    public Test updateTest(Long id, Test testDetails) {
        return testRepository.findById(id)
                .map(test -> {
                    test.setTitle(testDetails.getTitle());
                    test.setDescription(testDetails.getDescription());
                    test.setTimeLimit(testDetails.getTimeLimit());
                    test.setPassingMarks(testDetails.getPassingMarks());
                    test.setDifficulty(testDetails.getDifficulty());
                    test.setPublished(testDetails.getPublished());
                    test.setInstructions(testDetails.getInstructions());
                    
                    if (testDetails.getCategory() != null && testDetails.getCategory().getId() != null) {
                        Optional<Category> category = categoryRepository.findById(testDetails.getCategory().getId());
                        category.ifPresent(test::setCategory);
                    }
                    
                    return testRepository.save(test);
                })
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + id));
    }

    public void deleteTest(Long id) {
        testRepository.deleteById(id);
    }

    public Test addQuestionToTest(Long testId, Long questionId) {
        Optional<Test> testOpt = testRepository.findById(testId);
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        
        if (testOpt.isPresent() && questionOpt.isPresent()) {
            Test test = testOpt.get();
            Question question = questionOpt.get();
            
            test.addQuestion(question);
            return testRepository.save(test);
        }
        
        throw new RuntimeException("Test or Question not found");
    }

    public Test removeQuestionFromTest(Long testId, Long questionId) {
        Optional<Test> testOpt = testRepository.findById(testId);
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        
        if (testOpt.isPresent() && questionOpt.get() != null) {
            Test test = testOpt.get();
            Question question = questionOpt.get();
            
            test.removeQuestion(question);
            return testRepository.save(test);
        }
        
        throw new RuntimeException("Test or Question not found");
    }

    public Test publishTest(Long id) {
        return testRepository.findById(id)
                .map(test -> {
                    test.setPublished(true);
                    return testRepository.save(test);
                })
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + id));
    }

    public Test unpublishTest(Long id) {
        return testRepository.findById(id)
                .map(test -> {
                    test.setPublished(false);
                    return testRepository.save(test);
                })
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + id));
    }

    public List<Test> getMostPopularTests() {
        return testRepository.findMostPopularTests();
    }

    public List<Test> getRecentTests() {
        return testRepository.findRecentTests();
    }

    public List<Test> getTestsByAverageScore() {
        return testRepository.findTestsByAverageScore();
    }

    public Long getTestCountByCategory(Long categoryId) {
        return testRepository.countByCategory(categoryId);
    }

    public Long getTestCountByCreator(Long userId) {
        return testRepository.countByCreator(userId);
    }

    public Long getPublishedTestCount() {
        return testRepository.countPublishedTests();
    }

    public List<String> getAllPublishedDifficulties() {
        return testRepository.findAllPublishedDifficulties();
    }

    public boolean existsById(Long id) {
        return testRepository.existsById(id);
    }

    public Test updateTestStatistics(Long testId) {
        return testRepository.findById(testId)
                .map(test -> {
                    test.updateStatistics();
                    return testRepository.save(test);
                })
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + testId));
    }
}