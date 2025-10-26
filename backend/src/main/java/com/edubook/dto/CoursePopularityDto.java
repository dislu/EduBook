package com.edubook.dto;

public class CoursePopularityDto {
    private String name;
    private Long enrollments;

    public CoursePopularityDto() {}

    public CoursePopularityDto(String name, Long enrollments) {
        this.name = name;
        this.enrollments = enrollments;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(Long enrollments) {
        this.enrollments = enrollments;
    }
}