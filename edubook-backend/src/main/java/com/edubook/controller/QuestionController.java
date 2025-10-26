package com.edubook.controller;

import com.edubook.entity.Question;
import com.edubook.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/questions")
@CrossOrigin(origins = "*")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        List<Question> questions = questionService.getAllQuestions();
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        Optional<Question> question = questionService.getQuestionById(id);
        return question.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Question>> getQuestionsByCategory(@PathVariable Long categoryId) {
        List<Question> questions = questionService.getQuestionsByCategory(categoryId);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<Question>> getQuestionsByDifficulty(@PathVariable String difficulty) {
        List<Question> questions = questionService.getQuestionsByDifficulty(difficulty);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/type/{questionType}")
    public ResponseEntity<List<Question>> getQuestionsByType(@PathVariable String questionType) {
        List<Question> questions = questionService.getQuestionsByType(questionType);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Question>> searchQuestions(@RequestParam String keyword) {
        List<Question> questions = questionService.searchQuestions(keyword);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/random/category/{categoryId}")
    public ResponseEntity<List<Question>> getRandomQuestionsByCategory(
            @PathVariable Long categoryId, 
            @RequestParam(defaultValue = "10") int limit) {
        List<Question> questions = questionService.getRandomQuestionsByCategory(categoryId, limit);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/random/difficulty/{difficulty}")
    public ResponseEntity<List<Question>> getRandomQuestionsByDifficulty(
            @PathVariable String difficulty, 
            @RequestParam(defaultValue = "10") int limit) {
        List<Question> questions = questionService.getRandomQuestionsByDifficulty(difficulty, limit);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Question>> getQuestionsByCategoryAndDifficulty(
            @RequestParam Long categoryId, 
            @RequestParam String difficulty) {
        List<Question> questions = questionService.getQuestionsByCategoryAndDifficulty(categoryId, difficulty);
        return ResponseEntity.ok(questions);
    }

    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody Question question) {
        try {
            Question savedQuestion = questionService.createQuestion(question);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedQuestion);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        try {
            Question updatedQuestion = questionService.updateQuestion(id, question);
            return ResponseEntity.ok(updatedQuestion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        if (questionService.existsById(id)) {
            questionService.deleteQuestion(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/count/category/{categoryId}")
    public ResponseEntity<Long> getQuestionCountByCategory(@PathVariable Long categoryId) {
        Long count = questionService.getQuestionCountByCategory(categoryId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/difficulty/{difficulty}")
    public ResponseEntity<Long> getQuestionCountByDifficulty(@PathVariable String difficulty) {
        Long count = questionService.getQuestionCountByDifficulty(difficulty);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/difficulties")
    public ResponseEntity<List<String>> getAllDifficulties() {
        List<String> difficulties = questionService.getAllDifficulties();
        return ResponseEntity.ok(difficulties);
    }

    @GetMapping("/types")
    public ResponseEntity<List<String>> getAllQuestionTypes() {
        List<String> types = questionService.getAllQuestionTypes();
        return ResponseEntity.ok(types);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<Question>> createBulkQuestions(@RequestBody List<Question> questions) {
        try {
            List<Question> savedQuestions = questionService.saveAll(questions);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedQuestions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}