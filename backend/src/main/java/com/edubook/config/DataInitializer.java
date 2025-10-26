package com.edubook.config;

import com.edubook.entity.*;
import com.edubook.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        // Create Categories
        Category programming = createCategory("Programming", "Programming and software development", "code");
        Category dataScience = createCategory("Data Science", "Data analysis and machine learning", "analytics");
        Category webDev = createCategory("Web Development", "Frontend and backend web development", "web");
        Category mobile = createCategory("Mobile Development", "iOS and Android app development", "phone_android");

        // Create Admin User
        User admin = createUser("Admin User", "admin@edubook.com", "admin123", "ADMIN");

        // Create Instructors
        User instructor1 = createUser("John Smith", "john@edubook.com", "instructor123", "INSTRUCTOR");
        User instructor2 = createUser("Jane Doe", "jane@edubook.com", "instructor123", "INSTRUCTOR");

        // Create Students with different creation dates for analytics
        LocalDateTime baseDate = LocalDateTime.now().minusDays(30);
        for (int i = 1; i <= 50; i++) {
            User student = new User();
            student.setName("Student " + i);
            student.setEmail("student" + i + "@edubook.com");
            student.setPassword(passwordEncoder.encode("student123"));
            student.setRole("STUDENT");
            student.setEnabled(true);
            student.setEmailVerified(true);
            
            // Random creation date within last 30 days
            student.setCreatedAt(baseDate.plusDays(new Random().nextInt(30)));
            userRepository.save(student);
        }

        // Create Courses
        Course jsCourse = createCourse("JavaScript Basics", "Learn JavaScript fundamentals", instructor1, programming, 450);
        Course reactCourse = createCourse("React Development", "Build modern web apps with React", instructor1, webDev, 380);
        Course pythonCourse = createCourse("Python Programming", "Master Python programming", instructor2, programming, 320);
        Course dataScienceCourse = createCourse("Data Science Fundamentals", "Introduction to data science", instructor2, dataScience, 280);
        Course mlCourse = createCourse("Machine Learning", "Learn ML algorithms", instructor2, dataScience, 240);

        // Create Tests
        Test jsTest = createTest("JavaScript Quiz 1", "Basic JavaScript concepts", programming, instructor1);
        Test reactTest = createTest("React Test", "React components and hooks", webDev, instructor1);
        Test pythonTest = createTest("Python Basics", "Python syntax and data types", programming, instructor2);
        Test dataTest = createTest("Data Analysis", "Data manipulation with pandas", dataScience, instructor2);

        // Create Test Results with sample data
        List<User> students = userRepository.findAll().stream()
                .filter(u -> "STUDENT".equals(u.getRole()))
                .collect(Collectors.toList());

        Random random = new Random();
        
        // Generate test results for analytics
        for (Test test : Arrays.asList(jsTest, reactTest, pythonTest, dataTest)) {
            for (int i = 0; i < random.nextInt(20) + 10; i++) { // 10-30 results per test
                User randomStudent = students.get(random.nextInt(students.size()));
                
                TestResult result = new TestResult();
                result.setTest(test);
                result.setUser(randomStudent);
                result.setScore(random.nextInt(50) + 50); // Score between 50-100
                result.setScorePercentage((double) result.getScore());
                result.setCorrectAnswers(random.nextInt(8) + 7); // 7-15 correct answers
                result.setIncorrectAnswers(random.nextInt(5)); // 0-5 incorrect
                result.setUnanswered(random.nextInt(3)); // 0-3 unanswered
                result.setStatus("COMPLETED");
                result.setStartTime(LocalDateTime.now().minusDays(random.nextInt(30)));
                result.setEndTime(result.getStartTime().plusMinutes(random.nextInt(60) + 30));
                result.setTimeTaken((int) java.time.Duration.between(result.getStartTime(), result.getEndTime()).toMinutes());
                result.setPassed(result.getScore() >= 70);
                
                testResultRepository.save(result);
            }
        }
    }

    private Category createCategory(String name, String description, String icon) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setIcon(icon);
        return categoryRepository.save(category);
    }

    private User createUser(String name, String email, String password, String role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnabled(true);
        user.setEmailVerified(true);
        return userRepository.save(user);
    }

    private Course createCourse(String title, String description, User instructor, Category category, int enrollmentCount) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setInstructor(instructor);
        course.setCategory(category);
        course.setPublished(true);
        course.setEnrollmentCount(enrollmentCount);
        course.setRatingAverage(4.0 + new Random().nextDouble());
        course.setRatingCount(new Random().nextInt(100) + 50);
        course.setDuration(new Random().nextInt(20) + 10);
        course.setLevel("INTERMEDIATE");
        course.setPrice(java.math.BigDecimal.valueOf(new Random().nextInt(100) + 50));
        
        Course saved = courseRepository.save(course);
        
        // Create enrollments for analytics
        List<User> students = userRepository.findAll().stream()
                .filter(u -> "STUDENT".equals(u.getRole()))
                .limit(enrollmentCount / 10) // Sample enrollments
                .collect(Collectors.toList());
                
        for (User student : students) {
            Enrollment enrollment = new Enrollment();
            enrollment.setCourse(saved);
            enrollment.setUser(student);
            enrollment.setEnrolledAt(LocalDateTime.now().minusDays(new Random().nextInt(30)));
            enrollment.setProgress(new Random().nextInt(101));
            enrollment.setCompleted(enrollment.getProgress() == 100);
            enrollmentRepository.save(enrollment);
        }
        
        return saved;
    }

    private Test createTest(String title, String description, Category category, User createdBy) {
        Test test = new Test();
        test.setTitle(title);
        test.setDescription(description);
        test.setCategory(category);
        test.setCreatedBy(createdBy);
        test.setPublished(true);
        test.setTimeLimit(60);
        test.setTotalMarks(100);
        test.setPassingMarks(70);
        test.setDifficulty("INTERMEDIATE");
        test.setAttemptCount(new Random().nextInt(50) + 20);
        test.setAverageScore(70.0 + new Random().nextDouble() * 20);
        return testRepository.save(test);
    }
}