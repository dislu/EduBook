package com.edubook.dto;

public class TestPerformanceDto {
    private String testName;
    private Double averageScore;
    private Long totalAttempts;

    public TestPerformanceDto() {}

    public TestPerformanceDto(String testName, Double averageScore, Long totalAttempts) {
        this.testName = testName;
        this.averageScore = averageScore;
        this.totalAttempts = totalAttempts;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public Long getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(Long totalAttempts) {
        this.totalAttempts = totalAttempts;
    }
}