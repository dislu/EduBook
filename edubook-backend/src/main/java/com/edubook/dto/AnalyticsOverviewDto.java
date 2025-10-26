package com.edubook.dto;

public class AnalyticsOverviewDto {
    private Long totalUsers;
    private Long totalCourses;
    private Long totalTests;
    private Long totalEnrollments;

    public AnalyticsOverviewDto() {}

    public AnalyticsOverviewDto(Long totalUsers, Long totalCourses, Long totalTests, Long totalEnrollments) {
        this.totalUsers = totalUsers;
        this.totalCourses = totalCourses;
        this.totalTests = totalTests;
        this.totalEnrollments = totalEnrollments;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(Long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public Long getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(Long totalTests) {
        this.totalTests = totalTests;
    }

    public Long getTotalEnrollments() {
        return totalEnrollments;
    }

    public void setTotalEnrollments(Long totalEnrollments) {
        this.totalEnrollments = totalEnrollments;
    }
}