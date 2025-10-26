package com.edubook.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "test_results")
public class TestResult extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "time_taken")
    private Integer timeTaken; // in minutes

    @Column(name = "score")
    private Integer score;

    @Column(name = "total_score")
    private Integer totalScore;

    @Column(name = "score_percentage")
    private Double scorePercentage;

    @Column
    private String status = "IN_PROGRESS"; // IN_PROGRESS, COMPLETED, ABANDONED

    @Column
    private Boolean passed = false;

    @OneToMany(mappedBy = "testResult", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserAnswer> userAnswers = new ArrayList<>();

    @Column(name = "correct_answers")
    private Integer correctAnswers = 0;

    @Column(name = "incorrect_answers")
    private Integer incorrectAnswers = 0;

    @Column(name = "unanswered")
    private Integer unanswered = 0;

    // Constructors
    public TestResult() {}

    public TestResult(Test test, User user) {
        this.test = test;
        this.user = user;
        this.startTime = LocalDateTime.now();
        this.totalScore = test.getTotalMarks();
    }

    // Getters and Setters
    public Test getTest() {
        return test;
    }

    public void setTest(Test test) {
        this.test = test;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getTimeTaken() {
        return timeTaken;
    }

    public void setTimeTaken(Integer timeTaken) {
        this.timeTaken = timeTaken;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Double getScorePercentage() {
        return scorePercentage;
    }

    public void setScorePercentage(Double scorePercentage) {
        this.scorePercentage = scorePercentage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getPassed() {
        return passed;
    }

    public void setPassed(Boolean passed) {
        this.passed = passed;
    }

    public List<UserAnswer> getUserAnswers() {
        return userAnswers;
    }

    public void setUserAnswers(List<UserAnswer> userAnswers) {
        this.userAnswers = userAnswers;
    }

    public Integer getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(Integer correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public Integer getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public void setIncorrectAnswers(Integer incorrectAnswers) {
        this.incorrectAnswers = incorrectAnswers;
    }

    public Integer getUnanswered() {
        return unanswered;
    }

    public void setUnanswered(Integer unanswered) {
        this.unanswered = unanswered;
    }

    // Helper methods
    public void calculateScore() {
        this.score = userAnswers.stream()
                .mapToInt(answer -> answer.isCorrect() ? answer.getPointsEarned() : 0)
                .sum();
        
        if (totalScore != null && totalScore > 0) {
            this.scorePercentage = (score.doubleValue() / totalScore.doubleValue()) * 100;
        }
        
        this.passed = test.getPassingMarks() != null && score >= test.getPassingMarks();
    }

    public void finishTest() {
        this.endTime = LocalDateTime.now();
        this.status = "COMPLETED";
        
        if (startTime != null && endTime != null) {
            this.timeTaken = (int) java.time.Duration.between(startTime, endTime).toMinutes();
        }
        
        calculateAnswerStats();
        calculateScore();
    }

    private void calculateAnswerStats() {
        this.correctAnswers = (int) userAnswers.stream().filter(UserAnswer::isCorrect).count();
        this.incorrectAnswers = (int) userAnswers.stream().filter(answer -> !answer.isCorrect() && answer.getSelectedOption() != null).count();
        this.unanswered = test.getQuestions().size() - userAnswers.size();
    }
}