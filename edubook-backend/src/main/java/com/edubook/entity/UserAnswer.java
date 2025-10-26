package com.edubook.entity;

import javax.persistence.*;

@Entity
@Table(name = "user_answers")
public class UserAnswer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_result_id", nullable = false)
    private TestResult testResult;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "selected_option")
    private String selectedOption;

    @Column(name = "is_correct")
    private Boolean isCorrect = false;

    @Column(name = "points_earned")
    private Integer pointsEarned = 0;

    @Column(name = "time_spent")
    private Integer timeSpent; // in seconds

    // Constructors
    public UserAnswer() {}

    public UserAnswer(TestResult testResult, Question question, String selectedOption) {
        this.testResult = testResult;
        this.question = question;
        this.selectedOption = selectedOption;
        validateAnswer();
    }

    // Getters and Setters
    public TestResult getTestResult() {
        return testResult;
    }

    public void setTestResult(TestResult testResult) {
        this.testResult = testResult;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
        validateAnswer();
    }

    public Boolean isCorrect() {
        return isCorrect != null ? isCorrect : false;
    }

    public void setCorrect(Boolean correct) {
        isCorrect = correct;
    }

    public Integer getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public Integer getTimeSpent() {
        return timeSpent;
    }

    public void setTimeSpent(Integer timeSpent) {
        this.timeSpent = timeSpent;
    }

    // Helper methods
    public void validateAnswer() {
        if (question != null && selectedOption != null) {
            this.isCorrect = selectedOption.equals(question.getCorrectAnswer());
            this.pointsEarned = isCorrect ? question.getPoints() : 0;
        } else {
            this.isCorrect = false;
            this.pointsEarned = 0;
        }
    }
}