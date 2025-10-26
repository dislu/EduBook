# EduBook Backend Architecture

## Table of Contents
1. [Overview](#overview)
2. [Project Structure](#project-structure)
3. [Architecture Patterns](#architecture-patterns)
4. [Spring Boot Configuration](#spring-boot-configuration)
5. [Data Access Layer](#data-access-layer)
6. [Service Layer](#service-layer)
7. [Controller Layer](#controller-layer)
8. [Security Implementation](#security-implementation)
9. [Exception Handling](#exception-handling)
10. [Configuration Management](#configuration-management)

---

## Overview

The EduBook backend is built using Spring Boot framework following a layered architecture pattern. It implements RESTful APIs for the educational platform with comprehensive security, data validation, and error handling.

### Backend Technology Stack
- **Spring Boot 2.7.18**: Main application framework
- **Spring Security 5.7.x**: Authentication and authorization
- **Spring Data JPA 2.7.x**: Data persistence layer
- **H2 Database**: Development database
- **MySQL 8.0+**: Production database
- **Maven 3.8+**: Build and dependency management
- **Java 11+**: Programming language and runtime

---

## Project Structure

### Package Organization
```
src/main/java/com/edubook/
├── EduBookApplication.java           # Main application class
├── config/                          # Configuration classes
│   ├── SecurityConfig.java
│   ├── JwtConfig.java
│   ├── WebConfig.java
│   ├── DatabaseConfig.java
│   └── OpenApiConfig.java
├── controller/                      # REST controllers
│   ├── AuthController.java
│   ├── UserController.java
│   ├── CourseController.java
│   ├── TestController.java
│   ├── CategoryController.java
│   └── AdminController.java
├── service/                         # Business logic services
│   ├── impl/                        # Service implementations
│   ├── AuthService.java
│   ├── UserService.java
│   ├── CourseService.java
│   ├── TestService.java
│   ├── CategoryService.java
│   └── EmailService.java
├── repository/                      # Data access repositories
│   ├── UserRepository.java
│   ├── CourseRepository.java
│   ├── TestRepository.java
│   ├── QuestionRepository.java
│   ├── TestResultRepository.java
│   └── CategoryRepository.java
├── entity/                          # JPA entities
│   ├── User.java
│   ├── Course.java
│   ├── Test.java
│   ├── Question.java
│   ├── TestResult.java
│   ├── Category.java
│   ├── Enrollment.java
│   └── UserAnswer.java
├── dto/                             # Data transfer objects
│   ├── request/                     # Request DTOs
│   ├── response/                    # Response DTOs
│   ├── UserDto.java
│   ├── CourseDto.java
│   ├── TestDto.java
│   └── CategoryDto.java
├── security/                        # Security components
│   ├── JwtAuthenticationFilter.java
│   ├── JwtTokenProvider.java
│   ├── UserPrincipal.java
│   ├── CustomUserDetailsService.java
│   └── JwtAuthenticationEntryPoint.java
├── exception/                       # Exception handling
│   ├── GlobalExceptionHandler.java
│   ├── CustomExceptions.java
│   └── ErrorResponse.java
├── util/                           # Utility classes
│   ├── DateUtils.java
│   ├── ValidationUtils.java
│   ├── PasswordUtils.java
│   └── FileUtils.java
└── validation/                     # Custom validators
    ├── UniqueEmailValidator.java
    ├── PasswordStrengthValidator.java
    └── CourseAccessValidator.java

src/main/resources/
├── application.properties          # Main configuration
├── application-dev.properties      # Development configuration
├── application-prod.properties     # Production configuration
├── data.sql                       # Sample data for development
├── schema.sql                     # Database schema (if needed)
└── static/                        # Static resources
```

---

## Architecture Patterns

### Layered Architecture

The backend follows a strict layered architecture with clear separation of concerns:

```
┌─────────────────────────────────────┐
│           Controller Layer          │  ← REST endpoints, request/response handling
├─────────────────────────────────────┤
│            Service Layer            │  ← Business logic, transaction management
├─────────────────────────────────────┤
│          Repository Layer           │  ← Data access, query execution
├─────────────────────────────────────┤
│            Entity Layer             │  ← Domain models, JPA entities
└─────────────────────────────────────┘
```

### Repository Pattern Implementation

```java
// Generic repository interface
@NoRepositoryBean
public interface BaseRepository<T, ID> extends JpaRepository<T, ID> {
    
    @Query("SELECT e FROM #{#entityName} e WHERE e.active = true")
    List<T> findAllActive();
    
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = :id AND e.active = true")
    Optional<T> findByIdAndActive(@Param("id") ID id);
    
    @Modifying
    @Query("UPDATE #{#entityName} e SET e.active = false WHERE e.id = :id")
    void softDeleteById(@Param("id") ID id);
}

// Specific repository with custom queries
@Repository
public interface CourseRepository extends BaseRepository<Course, Long> {
    
    List<Course> findByCategoryIdAndActiveTrue(Long categoryId);
    
    List<Course> findByInstructorIdAndActiveTrue(Long instructorId);
    
    @Query("SELECT c FROM Course c WHERE " +
           "(LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "c.active = true")
    Page<Course> searchCourses(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT c FROM Course c " +
           "JOIN c.enrollments e " +
           "WHERE e.user.id = :userId AND e.status = 'ACTIVE' AND c.active = true")
    List<Course> findEnrolledCoursesByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId AND e.status = 'ACTIVE'")
    Long countActiveCourseEnrollments(@Param("courseId") Long courseId);
}
```

### Service Layer Pattern

```java
// Service interface
public interface CourseService {
    CourseDto createCourse(CreateCourseRequest request);
    CourseDto updateCourse(Long id, UpdateCourseRequest request);
    CourseDto getCourseById(Long id);
    Page<CourseDto> getAllCourses(Pageable pageable);
    Page<CourseDto> searchCourses(String keyword, Pageable pageable);
    List<CourseDto> getCoursesByCategory(Long categoryId);
    List<CourseDto> getCoursesByInstructor(Long instructorId);
    void deleteCourse(Long id);
    EnrollmentDto enrollInCourse(Long courseId, Long userId);
    void unenrollFromCourse(Long courseId, Long userId);
}

// Service implementation
@Service
@Transactional
public class CourseServiceImpl implements CourseService {
    
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseMapper courseMapper;
    
    public CourseServiceImpl(CourseRepository courseRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           EnrollmentRepository enrollmentRepository,
                           CourseMapper courseMapper) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseMapper = courseMapper;
    }
    
    @Override
    @Transactional
    public CourseDto createCourse(CreateCourseRequest request) {
        // Validation
        validateCreateCourseRequest(request);
        
        // Get instructor
        User instructor = userRepository.findById(request.getInstructorId())
            .orElseThrow(() -> new UserNotFoundException("Instructor not found with ID: " + request.getInstructorId()));
        
        if (!instructor.getRole().equals(UserRole.INSTRUCTOR) && !instructor.getRole().equals(UserRole.ADMIN)) {
            throw new UnauthorizedException("User is not authorized to create courses");
        }
        
        // Get category
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new CategoryNotFoundException("Category not found with ID: " + request.getCategoryId()));
        
        // Create course entity
        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setInstructor(instructor);
        course.setCategory(category);
        course.setPrice(request.getPrice());
        course.setDurationHours(request.getDurationHours());
        course.setDifficultyLevel(request.getDifficultyLevel());
        course.setActive(true);
        course.setCreatedDate(LocalDateTime.now());
        
        // Save course
        Course savedCourse = courseRepository.save(course);
        
        // Convert to DTO and return
        return courseMapper.toDto(savedCourse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CourseDto getCourseById(Long id) {
        Course course = courseRepository.findByIdAndActive(id)
            .orElseThrow(() -> new CourseNotFoundException("Course not found with ID: " + id));
        
        return courseMapper.toDto(course);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<CourseDto> searchCourses(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCourses(pageable);
        }
        
        Page<Course> courses = courseRepository.searchCourses(keyword.trim(), pageable);
        return courses.map(courseMapper::toDto);
    }
    
    @Override
    @Transactional
    public EnrollmentDto enrollInCourse(Long courseId, Long userId) {
        // Check if course exists and is active
        Course course = courseRepository.findByIdAndActive(courseId)
            .orElseThrow(() -> new CourseNotFoundException("Course not found with ID: " + courseId));
        
        // Check if user exists and is active
        User user = userRepository.findByIdAndActive(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        
        // Check if user is already enrolled
        Optional<Enrollment> existingEnrollment = enrollmentRepository.findByCourseIdAndUserId(courseId, userId);
        if (existingEnrollment.isPresent()) {
            if (existingEnrollment.get().getStatus() == EnrollmentStatus.ACTIVE) {
                throw new AlreadyEnrolledException("User is already enrolled in this course");
            } else {
                // Reactivate enrollment
                existingEnrollment.get().setStatus(EnrollmentStatus.ACTIVE);
                existingEnrollment.get().setEnrollmentDate(LocalDateTime.now());
                Enrollment reactivatedEnrollment = enrollmentRepository.save(existingEnrollment.get());
                return enrollmentMapper.toDto(reactivatedEnrollment);
            }
        }
        
        // Create new enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setEnrollmentDate(LocalDateTime.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        
        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        return enrollmentMapper.toDto(savedEnrollment);
    }
    
    private void validateCreateCourseRequest(CreateCourseRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new ValidationException("Course title is required");
        }
        
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            throw new ValidationException("Course description is required");
        }
        
        if (request.getPrice() != null && request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Course price cannot be negative");
        }
        
        if (request.getDurationHours() != null && request.getDurationHours() <= 0) {
            throw new ValidationException("Course duration must be positive");
        }
    }
}
```

---

## Spring Boot Configuration

### Main Application Class
```java
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.edubook.repository")
@EnableScheduling
@EnableAsync
@EnableCaching
public class EduBookApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EduBookApplication.class, args);
    }
    
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
            .setMatchingStrategy(MatchingStrategies.STRICT)
            .setFieldMatchingEnabled(true)
            .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);
        return mapper;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
    
    @Bean
    @Async
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("EduBook-");
        executor.initialize();
        return executor;
    }
}
```

### Database Configuration
```java
@Configuration
@EnableTransactionManagement
@Profile("!test")
public class DatabaseConfig {
    
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariDataSource dataSource() {
        return DataSourceBuilder.create()
            .type(HikariDataSource.class)
            .build();
    }
    
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(emf);
        return transactionManager;
    }
    
    @Bean
    @Profile("dev")
    public CommandLineRunner initDatabase(
        UserRepository userRepository,
        CategoryRepository categoryRepository,
        CourseRepository courseRepository,
        PasswordEncoder passwordEncoder) {
        
        return args -> {
            if (userRepository.count() == 0) {
                initializeData(userRepository, categoryRepository, courseRepository, passwordEncoder);
            }
        };
    }
    
    private void initializeData(
        UserRepository userRepository,
        CategoryRepository categoryRepository,
        CourseRepository courseRepository,
        PasswordEncoder passwordEncoder) {
        
        // Create admin user
        User admin = new User();
        admin.setEmail("admin@edubook.com");
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("Admin123!"));
        admin.setFullName("Administrator");
        admin.setRole(UserRole.ADMIN);
        admin.setActive(true);
        admin.setCreatedDate(LocalDateTime.now());
        userRepository.save(admin);
        
        // Create sample categories
        Category programming = new Category();
        programming.setName("Programming");
        programming.setDescription("Programming and software development courses");
        programming.setActive(true);
        categoryRepository.save(programming);
        
        Category dataScience = new Category();
        dataScience.setName("Data Science");
        dataScience.setDescription("Data science and analytics courses");
        dataScience.setActive(true);
        categoryRepository.save(dataScience);
        
        // Create instructor user
        User instructor = new User();
        instructor.setEmail("instructor@edubook.com");
        instructor.setUsername("instructor");
        instructor.setPassword(passwordEncoder.encode("Instructor123!"));
        instructor.setFullName("John Instructor");
        instructor.setRole(UserRole.INSTRUCTOR);
        instructor.setActive(true);
        instructor.setCreatedDate(LocalDateTime.now());
        userRepository.save(instructor);
        
        // Create sample course
        Course javaCourse = new Course();
        javaCourse.setTitle("Java Programming Fundamentals");
        javaCourse.setDescription("Learn Java programming from basics to advanced concepts");
        javaCourse.setInstructor(instructor);
        javaCourse.setCategory(programming);
        javaCourse.setPrice(new BigDecimal("99.99"));
        javaCourse.setDurationHours(40);
        javaCourse.setDifficultyLevel(DifficultyLevel.BEGINNER);
        javaCourse.setActive(true);
        javaCourse.setCreatedDate(LocalDateTime.now());
        courseRepository.save(javaCourse);
    }
}
```

### Web Configuration
```java
@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOriginPatterns("http://localhost:*", "https://*.edubook.com")
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);
    }
    
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.registerModule(new JavaTimeModule());
        converter.setObjectMapper(mapper);
        converters.add(converter);
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoggingInterceptor())
            .addPathPatterns("/api/**")
            .excludePathPatterns("/api/auth/login", "/api/auth/register");
    }
    
    @Bean
    public FilterRegistrationBean<RequestLoggingFilter> requestLoggingFilter() {
        FilterRegistrationBean<RequestLoggingFilter> registration = new FilterRegistrationBean<>();
        RequestLoggingFilter filter = new RequestLoggingFilter();
        filter.setIncludeQueryString(true);
        filter.setIncludePayload(true);
        filter.setMaxPayloadLength(1000);
        registration.setFilter(filter);
        registration.addUrlPatterns("/api/*");
        return registration;
    }
}
```

---

## Data Access Layer

### JPA Entity Design
```java
@Entity
@Table(name = "courses", indexes = {
    @Index(name = "idx_course_category", columnList = "category_id"),
    @Index(name = "idx_course_instructor", columnList = "instructor_id"),
    @Index(name = "idx_course_active", columnList = "active"),
    @Index(name = "idx_course_created_date", columnList = "created_date")
})
public class Course extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 300)
    @NotBlank(message = "Course title is required")
    @Size(max = 300, message = "Course title must not exceed 300 characters")
    private String title;
    
    @Column(columnDefinition = "TEXT")
    @NotBlank(message = "Course description is required")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @NotNull(message = "Course category is required")
    private Category category;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false)
    @NotNull(message = "Course instructor is required")
    private User instructor;
    
    @Column(precision = 10, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true, message = "Price cannot be negative")
    private BigDecimal price = BigDecimal.ZERO;
    
    @Column(name = "duration_hours")
    @Min(value = 1, message = "Duration must be at least 1 hour")
    private Integer durationHours;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", length = 20)
    private DifficultyLevel difficultyLevel = DifficultyLevel.BEGINNER;
    
    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;
    
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Enrollment> enrollments = new HashSet<>();
    
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Test> tests = new HashSet<>();
    
    // Constructors, getters, setters
    public Course() {}
    
    public Course(String title, String description, Category category, User instructor) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.instructor = instructor;
    }
    
    // Helper methods
    public int getEnrollmentCount() {
        return enrollments != null ? (int) enrollments.stream()
            .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
            .count() : 0;
    }
    
    public boolean isEnrolledBy(User user) {
        return enrollments != null && enrollments.stream()
            .anyMatch(e -> e.getUser().equals(user) && e.getStatus() == EnrollmentStatus.ACTIVE);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return Objects.equals(id, course.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

// Base entity for common fields
@MappedSuperclass
public abstract class BaseEntity {
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @CreationTimestamp
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
    
    @UpdateTimestamp
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    
    @Version
    private Long version;
    
    // Getters and setters
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    
    public LocalDateTime getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }
    
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
```

### Custom Repository Implementation
```java
@Repository
@Transactional(readOnly = true)
public class CourseRepositoryImpl implements CourseRepositoryCustom {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public Page<Course> findCoursesWithFilters(CourseFilter filter, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Course> query = cb.createQuery(Course.class);
        Root<Course> root = query.from(Course.class);
        
        List<Predicate> predicates = new ArrayList<>();
        
        // Base predicate: active courses only
        predicates.add(cb.isTrue(root.get("active")));
        
        // Category filter
        if (filter.getCategoryId() != null) {
            predicates.add(cb.equal(root.get("category").get("id"), filter.getCategoryId()));
        }
        
        // Instructor filter
        if (filter.getInstructorId() != null) {
            predicates.add(cb.equal(root.get("instructor").get("id"), filter.getInstructorId()));
        }
        
        // Price range filter
        if (filter.getMinPrice() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
        }
        if (filter.getMaxPrice() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
        }
        
        // Difficulty level filter
        if (filter.getDifficultyLevel() != null) {
            predicates.add(cb.equal(root.get("difficultyLevel"), filter.getDifficultyLevel()));
        }
        
        // Keyword search (title or description)
        if (filter.getKeyword() != null && !filter.getKeyword().trim().isEmpty()) {
            String keyword = "%" + filter.getKeyword().toLowerCase() + "%";
            Predicate titleMatch = cb.like(cb.lower(root.get("title")), keyword);
            Predicate descMatch = cb.like(cb.lower(root.get("description")), keyword);
            predicates.add(cb.or(titleMatch, descMatch));
        }
        
        query.where(predicates.toArray(new Predicate[0]));
        
        // Apply sorting
        if (pageable.getSort().isSorted()) {
            List<Order> orders = new ArrayList<>();
            for (Sort.Order sortOrder : pageable.getSort()) {
                if (sortOrder.isAscending()) {
                    orders.add(cb.asc(root.get(sortOrder.getProperty())));
                } else {
                    orders.add(cb.desc(root.get(sortOrder.getProperty())));
                }
            }
            query.orderBy(orders);
        }
        
        // Execute query
        TypedQuery<Course> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        
        List<Course> courses = typedQuery.getResultList();
        
        // Count query for pagination
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Course> countRoot = countQuery.from(Course.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(predicates.toArray(new Predicate[0]));
        
        Long total = entityManager.createQuery(countQuery).getSingleResult();
        
        return new PageImpl<>(courses, pageable, total);
    }
    
    @Override
    public List<CourseStatistics> getCourseStatistics(Long instructorId) {
        String jpql = """
            SELECT new com.edubook.dto.CourseStatistics(
                c.id,
                c.title,
                COUNT(e.id),
                AVG(tr.percentage),
                COUNT(tr.id)
            )
            FROM Course c
            LEFT JOIN c.enrollments e ON e.status = 'ACTIVE'
            LEFT JOIN c.tests t
            LEFT JOIN TestResult tr ON tr.test = t
            WHERE c.instructor.id = :instructorId AND c.active = true
            GROUP BY c.id, c.title
            ORDER BY c.createdDate DESC
        """;
        
        return entityManager.createQuery(jpql, CourseStatistics.class)
            .setParameter("instructorId", instructorId)
            .getResultList();
    }
}
```

---

## Service Layer

### Transaction Management
```java
@Service
@Transactional
public class TestServiceImpl implements TestService {
    
    private final TestRepository testRepository;
    private final TestResultRepository testResultRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional(readOnly = true)
    public TestDto getTestById(Long id) {
        Test test = testRepository.findByIdAndActive(id)
            .orElseThrow(() -> new TestNotFoundException("Test not found with ID: " + id));
        
        return testMapper.toDto(test);
    }
    
    @Override
    @Transactional
    public TestResultDto submitTest(Long testId, SubmitTestRequest request) {
        // Get test and validate
        Test test = testRepository.findByIdAndActive(testId)
            .orElseThrow(() -> new TestNotFoundException("Test not found with ID: " + testId));
        
        // Get user
        User user = getCurrentUser();
        
        // Check if user is enrolled in the course
        if (!test.getCourse().isEnrolledBy(user)) {
            throw new UnauthorizedException("User is not enrolled in the course");
        }
        
        // Check attempt limits
        long attemptCount = testResultRepository.countByTestIdAndUserId(testId, user.getId());
        if (attemptCount >= test.getMaxAttempts()) {
            throw new MaxAttemptsExceededException("Maximum attempts exceeded for this test");
        }
        
        // Create test result
        TestResult testResult = new TestResult();
        testResult.setTest(test);
        testResult.setUser(user);
        testResult.setStartTime(request.getStartTime());
        testResult.setEndTime(LocalDateTime.now());
        testResult.setStatus(TestStatus.COMPLETED);
        
        // Calculate score
        int totalScore = 0;
        int totalMarks = 0;
        
        List<UserAnswer> userAnswers = new ArrayList<>();
        
        for (AnswerDto answerDto : request.getAnswers()) {
            Question question = test.getQuestions().stream()
                .filter(q -> q.getId().equals(answerDto.getQuestionId()))
                .findFirst()
                .orElseThrow(() -> new QuestionNotFoundException("Question not found"));
            
            UserAnswer userAnswer = new UserAnswer();
            userAnswer.setTestResult(testResult);
            userAnswer.setQuestion(question);
            userAnswer.setSelectedAnswer(answerDto.getSelectedAnswer());
            
            boolean isCorrect = question.getCorrectAnswer().equals(answerDto.getSelectedAnswer());
            userAnswer.setCorrect(isCorrect);
            
            if (isCorrect) {
                totalScore += question.getMarks();
            }
            totalMarks += question.getMarks();
            
            userAnswers.add(userAnswer);
        }
        
        testResult.setScore(totalScore);
        testResult.setTotalMarks(totalMarks);
        testResult.setPercentage(totalMarks > 0 ? (totalScore * 100.0 / totalMarks) : 0.0);
        testResult.setPassed(testResult.getPercentage() >= test.getPassingMarks());
        
        // Save test result
        TestResult savedResult = testResultRepository.save(testResult);
        
        // Save user answers
        userAnswers.forEach(ua -> ua.setTestResult(savedResult));
        userAnswerRepository.saveAll(userAnswers);
        
        // Send notification (async)
        notificationService.sendTestCompletionNotification(user, test, savedResult);
        
        return testResultMapper.toDto(savedResult);
    }
    
    @Override
    @Transactional
    @Async
    public CompletableFuture<Void> generateTestReport(Long testResultId) {
        TestResult testResult = testResultRepository.findById(testResultId)
            .orElseThrow(() -> new TestResultNotFoundException("Test result not found"));
        
        try {
            // Generate PDF report
            byte[] reportPdf = reportGenerator.generateTestReport(testResult);
            
            // Save to file storage
            String fileName = String.format("test_report_%s_%s.pdf", 
                testResult.getUser().getId(), 
                testResult.getId());
            
            fileStorageService.saveFile(fileName, reportPdf);
            
            // Update test result with report URL
            testResult.setReportUrl("/api/files/reports/" + fileName);
            testResultRepository.save(testResult);
            
            // Send email with report
            emailService.sendTestReportEmail(testResult.getUser().getEmail(), fileName, reportPdf);
            
        } catch (Exception e) {
            logger.error("Failed to generate test report for test result ID: " + testResultId, e);
            throw new ReportGenerationException("Failed to generate test report", e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userRepository.findById(userPrincipal.getId())
            .orElseThrow(() -> new UserNotFoundException("Current user not found"));
    }
}
```

### Event-Driven Architecture
```java
// Domain events
public abstract class DomainEvent {
    private final LocalDateTime occurredOn;
    private final String eventType;
    
    protected DomainEvent(String eventType) {
        this.eventType = eventType;
        this.occurredOn = LocalDateTime.now();
    }
    
    // Getters
    public LocalDateTime getOccurredOn() { return occurredOn; }
    public String getEventType() { return eventType; }
}

public class CourseEnrollmentEvent extends DomainEvent {
    private final Long userId;
    private final Long courseId;
    private final String userEmail;
    private final String courseName;
    
    public CourseEnrollmentEvent(Long userId, Long courseId, String userEmail, String courseName) {
        super("COURSE_ENROLLMENT");
        this.userId = userId;
        this.courseId = courseId;
        this.userEmail = userEmail;
        this.courseName = courseName;
    }
    
    // Getters
    public Long getUserId() { return userId; }
    public Long getCourseId() { return courseId; }
    public String getUserEmail() { return userEmail; }
    public String getCourseName() { return courseName; }
}

// Event publisher
@Component
public class DomainEventPublisher {
    
    private final ApplicationEventPublisher eventPublisher;
    
    public DomainEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }
    
    public void publish(DomainEvent event) {
        eventPublisher.publishEvent(event);
    }
}

// Event listeners
@Component
public class CourseEventListener {
    
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;
    
    @EventListener
    @Async
    public void handleCourseEnrollment(CourseEnrollmentEvent event) {
        try {
            // Send welcome email
            emailService.sendCourseEnrollmentEmail(
                event.getUserEmail(),
                event.getCourseName()
            );
            
            // Create notification
            notificationService.createEnrollmentNotification(
                event.getUserId(),
                event.getCourseId()
            );
            
            // Track analytics
            analyticsService.trackEnrollment(
                event.getUserId(),
                event.getCourseId()
            );
            
        } catch (Exception e) {
            logger.error("Failed to handle course enrollment event", e);
        }
    }
    
    @EventListener
    @Async
    public void handleTestCompletion(TestCompletionEvent event) {
        try {
            // Update user progress
            progressService.updateTestProgress(
                event.getUserId(),
                event.getTestId(),
                event.getScore(),
                event.isPassed()
            );
            
            // Send result email
            if (event.isPassed()) {
                emailService.sendTestPassedEmail(
                    event.getUserEmail(),
                    event.getTestName(),
                    event.getScore()
                );
            }
            
            // Update course completion status
            courseProgressService.checkCourseCompletion(
                event.getUserId(),
                event.getCourseId()
            );
            
        } catch (Exception e) {
            logger.error("Failed to handle test completion event", e);
        }
    }
}
```

---

This comprehensive backend architecture document provides detailed guidance for developing and maintaining the EduBook Spring Boot application with industry best practices for scalability, security, and maintainability.