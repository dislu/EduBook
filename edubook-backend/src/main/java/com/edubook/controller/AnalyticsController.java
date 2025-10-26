package com.edubook.controller;

import com.edubook.dto.AnalyticsOverviewDto;
import com.edubook.dto.UserGrowthDto;
import com.edubook.dto.CoursePopularityDto;
import com.edubook.dto.TestPerformanceDto;
import com.edubook.dto.CategoryDistributionDto;
import com.edubook.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnalytics(@RequestParam(defaultValue = "7d") String timeRange) {
        Map<String, Object> analytics = new HashMap<>();
        
        // Get overview statistics
        AnalyticsOverviewDto overview = analyticsService.getOverviewStatistics();
        analytics.put("overview", overview);
        
        // Get user growth data
        List<UserGrowthDto> userGrowth = analyticsService.getUserGrowthData(timeRange);
        analytics.put("userGrowth", userGrowth);
        
        // Get course popularity data
        List<CoursePopularityDto> coursePopularity = analyticsService.getCoursePopularityData();
        analytics.put("coursePopularity", coursePopularity);
        
        // Get test performance data
        List<TestPerformanceDto> testPerformance = analyticsService.getTestPerformanceData();
        analytics.put("testPerformance", testPerformance);
        
        // Get category distribution
        List<CategoryDistributionDto> categoryDistribution = analyticsService.getCategoryDistributionData();
        analytics.put("categoryDistribution", categoryDistribution);
        
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/analytics/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AnalyticsOverviewDto> getOverviewStatistics() {
        AnalyticsOverviewDto overview = analyticsService.getOverviewStatistics();
        return ResponseEntity.ok(overview);
    }

    @GetMapping("/analytics/user-growth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserGrowthDto>> getUserGrowth(@RequestParam(defaultValue = "7d") String timeRange) {
        List<UserGrowthDto> userGrowth = analyticsService.getUserGrowthData(timeRange);
        return ResponseEntity.ok(userGrowth);
    }

    @GetMapping("/analytics/course-popularity")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CoursePopularityDto>> getCoursePopularity() {
        List<CoursePopularityDto> coursePopularity = analyticsService.getCoursePopularityData();
        return ResponseEntity.ok(coursePopularity);
    }

    @GetMapping("/analytics/test-performance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TestPerformanceDto>> getTestPerformance() {
        List<TestPerformanceDto> testPerformance = analyticsService.getTestPerformanceData();
        return ResponseEntity.ok(testPerformance);
    }

    @GetMapping("/analytics/category-distribution")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CategoryDistributionDto>> getCategoryDistribution() {
        List<CategoryDistributionDto> categoryDistribution = analyticsService.getCategoryDistributionData();
        return ResponseEntity.ok(categoryDistribution);
    }
}