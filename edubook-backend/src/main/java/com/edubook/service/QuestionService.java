package com.edubook.service;

import com.edubook.entity.Question;
import com.edubook.entity.Category;
import com.edubook.repository.QuestionRepository;
import com.edubook.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public Optional<Question> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }

    public List<Question> getQuestionsByCategory(Long categoryId) {
        return questionRepository.findByCategoryId(categoryId);
    }

    public List<Question> getQuestionsByDifficulty(String difficulty) {
        return questionRepository.findByDifficulty(difficulty);
    }

    public List<Question> getQuestionsByType(String questionType) {
        return questionRepository.findByQuestionType(questionType);
    }

    public List<Question> searchQuestions(String keyword) {
        return questionRepository.findByQuestionTextContainingIgnoreCase(keyword);
    }

    public Question createQuestion(Question question) {
        if (question.getCategory() != null && question.getCategory().getId() != null) {
            Optional<Category> category = categoryRepository.findById(question.getCategory().getId());
            category.ifPresent(question::setCategory);
        }
        
        // Set default values
        if (question.getQuestionType() == null) {
            question.setQuestionType("MULTIPLE_CHOICE");
        }
        if (question.getDifficulty() == null) {
            question.setDifficulty("MEDIUM");
        }
        if (question.getPoints() == null) {
            question.setPoints(1);
        }

        return questionRepository.save(question);
    }

    public Question updateQuestion(Long id, Question questionDetails) {
        return questionRepository.findById(id)
                .map(question -> {
                    question.setQuestionText(questionDetails.getQuestionText());
                    question.setQuestionType(questionDetails.getQuestionType());
                    question.setOptions(questionDetails.getOptions());
                    question.setCorrectAnswer(questionDetails.getCorrectAnswer());
                    question.setExplanation(questionDetails.getExplanation());
                    question.setDifficulty(questionDetails.getDifficulty());
                    question.setPoints(questionDetails.getPoints());
                    
                    if (questionDetails.getCategory() != null && questionDetails.getCategory().getId() != null) {
                        Optional<Category> category = categoryRepository.findById(questionDetails.getCategory().getId());
                        category.ifPresent(question::setCategory);
                    }
                    
                    return questionRepository.save(question);
                })
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    public List<Question> getRandomQuestionsByCategory(Long categoryId, int limit) {
        return questionRepository.findRandomQuestionsByCategory(categoryId, limit);
    }

    public List<Question> getRandomQuestionsByDifficulty(String difficulty, int limit) {
        return questionRepository.findRandomQuestionsByDifficulty(difficulty, limit);
    }

    public List<Question> getQuestionsByCategoryAndDifficulty(Long categoryId, String difficulty) {
        return questionRepository.findByCategoryAndDifficulty(categoryId, difficulty);
    }

    public Long getQuestionCountByCategory(Long categoryId) {
        return questionRepository.countByCategory(categoryId);
    }

    public Long getQuestionCountByDifficulty(String difficulty) {
        return questionRepository.countByDifficulty(difficulty);
    }

    public List<String> getAllDifficulties() {
        return questionRepository.findAllDifficulties();
    }

    public List<String> getAllQuestionTypes() {
        return questionRepository.findAllQuestionTypes();
    }

    public boolean existsById(Long id) {
        return questionRepository.existsById(id);
    }

    public List<Question> saveAll(List<Question> questions) {
        return questionRepository.saveAll(questions);
    }
}