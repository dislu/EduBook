package com.edubook.service;

import com.edubook.dto.*;
import com.edubook.entity.User;
import com.edubook.entity.Course;
import com.edubook.entity.Test;
import com.edubook.entity.Category;
import com.edubook.entity.Enrollment;
import com.edubook.entity.TestResult;
import com.edubook.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    public AnalyticsOverviewDto getOverviewStatistics() {
        Long totalUsers = userRepository.count();
        Long totalCourses = courseRepository.count();
        Long totalTests = testRepository.count();
        Long totalEnrollments = enrollmentRepository.count();

        return new AnalyticsOverviewDto(totalUsers, totalCourses, totalTests, totalEnrollments);
    }

    public List<UserGrowthDto> getUserGrowthData(String timeRange) {
        List<UserGrowthDto> growthData = new ArrayList<>();
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate;

        switch (timeRange) {
            case "1d":
                startDate = endDate.minusDays(1);
                break;
            case "7d":
                startDate = endDate.minusDays(7);
                break;
            case "30d":
                startDate = endDate.minusDays(30);
                break;
            case "90d":
                startDate = endDate.minusDays(90);
                break;
            default:
                startDate = endDate.minusDays(7);
        }

        // Get users created within the time range
        List<User> users = userRepository.findByCreatedAtBetween(startDate, endDate);
        
        // Group by date and count
        Map<String, Long> userCountByDate = users.stream()
                .collect(Collectors.groupingBy(
                        user -> user.getCreatedAt().toLocalDate().toString(),
                        Collectors.counting()
                ));

        // Fill in missing dates with 0 counts
        LocalDateTime currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            String dateStr = currentDate.toLocalDate().toString();
            Long count = userCountByDate.getOrDefault(dateStr, 0L);
            growthData.add(new UserGrowthDto(dateStr, count));
            currentDate = currentDate.plusDays(1);
        }

        return growthData;
    }

    public List<CoursePopularityDto> getCoursePopularityData() {
        List<Object[]> results = enrollmentRepository.findTopCoursesByEnrollmentCount();
        
        return results.stream()
                .map(result -> new CoursePopularityDto((String) result[0], (Long) result[1]))
                .collect(Collectors.toList());
    }

    public List<TestPerformanceDto> getTestPerformanceData() {
        List<Object[]> results = testResultRepository.findTestPerformanceData();
        
        return results.stream()
                .map(result -> new TestPerformanceDto(
                        (String) result[0], 
                        (Double) result[1], 
                        (Long) result[2]
                ))
                .collect(Collectors.toList());
    }

    public List<CategoryDistributionDto> getCategoryDistributionData() {
        List<Object[]> results = courseRepository.findCategoryDistribution();
        
        // Define colors for categories
        String[] colors = {"#8884d8", "#82ca9d", "#ffc658", "#ff7300", "#0088fe"};
        
        List<CategoryDistributionDto> distribution = new ArrayList<>();
        for (int i = 0; i < results.size() && i < colors.length; i++) {
            Object[] result = results.get(i);
            distribution.add(new CategoryDistributionDto(
                    (String) result[0],
                    (Long) result[1],
                    colors[i]
            ));
        }
        
        return distribution;
    }
}