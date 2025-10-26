# EduBook Testing Guide

## Table of Contents
1. [Testing Overview](#testing-overview)
2. [Testing Strategy](#testing-strategy)
3. [Unit Testing](#unit-testing)
4. [Integration Testing](#integration-testing)
5. [End-to-End Testing](#end-to-end-testing)
6. [API Testing](#api-testing)
7. [Security Testing](#security-testing)
8. [Performance Testing](#performance-testing)
9. [Test Data Management](#test-data-management)
10. [Test Environment Setup](#test-environment-setup)
11. [Testing Best Practices](#testing-best-practices)
12. [Continuous Integration Testing](#continuous-integration-testing)

---

## Testing Overview

The EduBook platform follows a comprehensive testing strategy to ensure code quality, functionality, and reliability. Our testing approach covers multiple layers from unit tests to end-to-end scenarios, ensuring robust validation of the educational platform.

### Testing Pyramid
```
                    /\
                   /  \
                  / E2E \
                 /Tests \
                /________\
               /          \
              / Integration \
             /    Tests     \
            /________________\
           /                  \
          /    Unit Tests      \
         /____________________\
```

### Testing Principles
- **Test Early and Often**: Testing integrated into development workflow
- **Test Pyramid Structure**: More unit tests, fewer integration tests, minimal E2E tests
- **Fail Fast**: Quick feedback on test failures
- **Test Isolation**: Independent, repeatable tests
- **Test Coverage**: Aim for 80%+ code coverage with meaningful tests
- **Behavior-Driven Testing**: Focus on user behavior and business requirements

### Testing Framework Stack
- **Backend Testing**: JUnit 5, Mockito, Spring Boot Test, TestContainers
- **Frontend Testing**: Jest, React Testing Library, Cypress
- **API Testing**: RestAssured, Postman/Newman
- **Performance Testing**: JMeter, Artillery
- **Security Testing**: OWASP ZAP, SonarQube
- **Database Testing**: H2 in-memory database, TestContainers

---

## Testing Strategy

### Test Categories

#### 1. Unit Tests (70% of total tests)
- **Purpose**: Test individual components in isolation
- **Scope**: Single methods, classes, or small units of code
- **Speed**: Very fast (< 100ms per test)
- **Dependencies**: Mocked external dependencies

#### 2. Integration Tests (20% of total tests)
- **Purpose**: Test interaction between components
- **Scope**: Multiple components, database interactions, external services
- **Speed**: Moderate (< 5 seconds per test)
- **Dependencies**: Real or containerized dependencies

#### 3. End-to-End Tests (10% of total tests)
- **Purpose**: Test complete user workflows
- **Scope**: Full application stack including UI
- **Speed**: Slow (30+ seconds per test)
- **Dependencies**: Complete application environment

### Testing Coverage Goals

| Component | Unit Test Coverage | Integration Test Coverage | E2E Test Coverage |
|-----------|-------------------|---------------------------|-------------------|
| Controllers | 90%+ | 100% | Key workflows |
| Services | 95%+ | 80%+ | Critical paths |
| Repositories | 85%+ | 100% | Data operations |
| Utilities | 95%+ | N/A | N/A |
| Frontend Components | 80%+ | 70%+ | User journeys |

---

## Unit Testing

### Backend Unit Testing with JUnit 5

#### Test Configuration
```java
// src/test/java/com/edubook/config/TestConfig.java
@TestConfiguration
@EnableJpaRepositories(basePackages = "com.edubook.repository")
@EntityScan(basePackages = "com.edubook.entity")
public class TestConfig {
    
    @Bean
    @Primary
    public Clock testClock() {
        return Clock.fixed(Instant.parse("2023-01-01T00:00:00Z"), ZoneOffset.UTC);
    }
    
    @Bean
    @Primary
    public PasswordEncoder testPasswordEncoder() {
        // Use weaker encoding for faster tests
        return new BCryptPasswordEncoder(4);
    }
}
```

#### Service Layer Testing
```java
// src/test/java/com/edubook/service/CourseServiceTest.java
@ExtendWith(MockitoExtension.class)
@DisplayName("Course Service Tests")
class CourseServiceTest {
    
    @Mock
    private CourseRepository courseRepository;
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private EnrollmentRepository enrollmentRepository;
    
    @InjectMocks
    private CourseService courseService;
    
    private Course sampleCourse;
    private User instructor;
    private Category category;
    
    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Programming")
                .active(true)
                .build();
                
        instructor = User.builder()
                .id(1L)
                .username("instructor")
                .email("instructor@test.com")
                .role(Role.INSTRUCTOR)
                .active(true)
                .build();
                
        sampleCourse = Course.builder()
                .id(1L)
                .title("Java Fundamentals")
                .description("Learn Java programming")
                .category(category)
                .instructor(instructor)
                .price(BigDecimal.valueOf(99.99))
                .active(true)
                .build();
    }
    
    @Nested
    @DisplayName("Create Course Tests")
    class CreateCourseTests {
        
        @Test
        @DisplayName("Should create course successfully with valid data")
        void shouldCreateCourseSuccessfully() {
            // Given
            CreateCourseRequest request = CreateCourseRequest.builder()
                    .title("Java Fundamentals")
                    .description("Learn Java programming")
                    .categoryId(1L)
                    .price(BigDecimal.valueOf(99.99))
                    .build();
                    
            when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
            when(userRepository.findByUsername("instructor")).thenReturn(Optional.of(instructor));
            when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);
            
            // When
            CourseResponse response = courseService.createCourse(request, "instructor");
            
            // Then
            assertThat(response).isNotNull();
            assertThat(response.getTitle()).isEqualTo("Java Fundamentals");
            assertThat(response.getPrice()).isEqualTo(BigDecimal.valueOf(99.99));
            
            verify(courseRepository).save(argThat(course -> 
                course.getTitle().equals("Java Fundamentals") &&
                course.getCategory().equals(category) &&
                course.getInstructor().equals(instructor)
            ));
        }
        
        @Test
        @DisplayName("Should throw exception when category not found")
        void shouldThrowExceptionWhenCategoryNotFound() {
            // Given
            CreateCourseRequest request = CreateCourseRequest.builder()
                    .title("Java Fundamentals")
                    .categoryId(999L)
                    .build();
                    
            when(categoryRepository.findById(999L)).thenReturn(Optional.empty());
            
            // When & Then
            assertThatThrownBy(() -> courseService.createCourse(request, "instructor"))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("Category not found with id: 999");
                    
            verify(courseRepository, never()).save(any());
        }
        
        @Test
        @DisplayName("Should throw exception when instructor not found")
        void shouldThrowExceptionWhenInstructorNotFound() {
            // Given
            CreateCourseRequest request = CreateCourseRequest.builder()
                    .title("Java Fundamentals")
                    .categoryId(1L)
                    .build();
                    
            when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
            
            // When & Then
            assertThatThrownBy(() -> courseService.createCourse(request, "nonexistent"))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("User not found: nonexistent");
        }
    }
    
    @Nested
    @DisplayName("Course Enrollment Tests")
    class CourseEnrollmentTests {
        
        @Test
        @DisplayName("Should enroll student successfully")
        void shouldEnrollStudentSuccessfully() {
            // Given
            User student = User.builder()
                    .id(2L)
                    .username("student")
                    .role(Role.STUDENT)
                    .build();
                    
            when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
            when(userRepository.findByUsername("student")).thenReturn(Optional.of(student));
            when(enrollmentRepository.existsByUserIdAndCourseId(2L, 1L)).thenReturn(false);
            
            Enrollment savedEnrollment = Enrollment.builder()
                    .id(1L)
                    .user(student)
                    .course(sampleCourse)
                    .status(EnrollmentStatus.ACTIVE)
                    .build();
                    
            when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(savedEnrollment);
            
            // When
            EnrollmentResponse response = courseService.enrollStudent(1L, "student");
            
            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
            assertThat(response.getCourseTitle()).isEqualTo("Java Fundamentals");
            
            verify(enrollmentRepository).save(argThat(enrollment ->
                enrollment.getUser().equals(student) &&
                enrollment.getCourse().equals(sampleCourse) &&
                enrollment.getStatus() == EnrollmentStatus.ACTIVE
            ));
        }
        
        @Test
        @DisplayName("Should throw exception when already enrolled")
        void shouldThrowExceptionWhenAlreadyEnrolled() {
            // Given
            when(courseRepository.findById(1L)).thenReturn(Optional.of(sampleCourse));
            when(enrollmentRepository.existsByUserIdAndCourseId(2L, 1L)).thenReturn(true);
            
            // When & Then
            assertThatThrownBy(() -> courseService.enrollStudent(1L, "student"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("User is already enrolled in this course");
        }
    }
    
    @Nested
    @DisplayName("Course Search Tests")
    class CourseSearchTests {
        
        @Test
        @DisplayName("Should return courses by category")
        void shouldReturnCoursesByCategory() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);
            Page<Course> coursePage = new PageImpl<>(List.of(sampleCourse));
            
            when(courseRepository.findByCategoryIdAndActiveTrue(1L, pageable))
                    .thenReturn(coursePage);
            
            // When
            Page<CourseResponse> result = courseService.getCoursesByCategory(1L, pageable);
            
            // Then
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getTitle()).isEqualTo("Java Fundamentals");
            
            verify(courseRepository).findByCategoryIdAndActiveTrue(1L, pageable);
        }
    }
    
    @Test
    @DisplayName("Should calculate correct course statistics")
    void shouldCalculateCorrectCourseStatistics() {
        // Given
        when(courseRepository.countByInstructorId(1L)).thenReturn(5L);
        when(enrollmentRepository.countByCourseInstructorId(1L)).thenReturn(150L);
        when(courseRepository.findAverageRatingByInstructorId(1L)).thenReturn(4.5);
        
        // When
        CourseStatistics stats = courseService.getInstructorStatistics(1L);
        
        // Then
        assertThat(stats.getTotalCourses()).isEqualTo(5L);
        assertThat(stats.getTotalStudents()).isEqualTo(150L);
        assertThat(stats.getAverageRating()).isEqualTo(4.5);
    }
}
```

#### Repository Layer Testing
```java
// src/test/java/com/edubook/repository/CourseRepositoryTest.java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("Course Repository Tests")
class CourseRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private CourseRepository courseRepository;
    
    private Category category;
    private User instructor;
    
    @BeforeEach
    void setUp() {
        category = Category.builder()
                .name("Programming")
                .active(true)
                .build();
        entityManager.persistAndFlush(category);
        
        instructor = User.builder()
                .username("instructor")
                .email("instructor@test.com")
                .password("password")
                .fullName("Test Instructor")
                .role(Role.INSTRUCTOR)
                .active(true)
                .build();
        entityManager.persistAndFlush(instructor);
    }
    
    @Test
    @DisplayName("Should find active courses by category")
    void shouldFindActiveCoursesByCategory() {
        // Given
        Course activeCourse = Course.builder()
                .title("Active Course")
                .description("Description")
                .category(category)
                .instructor(instructor)
                .active(true)
                .build();
        entityManager.persistAndFlush(activeCourse);
        
        Course inactiveCourse = Course.builder()
                .title("Inactive Course")
                .description("Description")
                .category(category)
                .instructor(instructor)
                .active(false)
                .build();
        entityManager.persistAndFlush(inactiveCourse);
        
        Pageable pageable = PageRequest.of(0, 10);
        
        // When
        Page<Course> result = courseRepository.findByCategoryIdAndActiveTrue(category.getId(), pageable);
        
        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Active Course");
        assertThat(result.getContent().get(0).isActive()).isTrue();
    }
    
    @Test
    @DisplayName("Should find courses by title containing keyword")
    void shouldFindCoursesByTitleContaining() {
        // Given
        Course javaCourse = Course.builder()
                .title("Java Programming Fundamentals")
                .description("Learn Java")
                .category(category)
                .instructor(instructor)
                .active(true)
                .build();
        entityManager.persistAndFlush(javaCourse);
        
        Course pythonCourse = Course.builder()
                .title("Python for Beginners")
                .description("Learn Python")
                .category(category)
                .instructor(instructor)
                .active(true)
                .build();
        entityManager.persistAndFlush(pythonCourse);
        
        // When
        List<Course> result = courseRepository.findByTitleContainingIgnoreCase("java");
        
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).contains("Java");
    }
    
    @Test
    @DisplayName("Should count courses by instructor")
    void shouldCountCoursesByInstructor() {
        // Given
        for (int i = 0; i < 3; i++) {
            Course course = Course.builder()
                    .title("Course " + i)
                    .description("Description " + i)
                    .category(category)
                    .instructor(instructor)
                    .active(true)
                    .build();
            entityManager.persistAndFlush(course);
        }
        
        // When
        Long count = courseRepository.countByInstructorId(instructor.getId());
        
        // Then
        assertThat(count).isEqualTo(3L);
    }
}
```

### Frontend Unit Testing with Jest and React Testing Library

#### Component Testing
```javascript
// src/components/CourseCard/CourseCard.test.js
import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import { ThemeProvider } from '@mui/material/styles';
import CourseCard from './CourseCard';
import { createTheme } from '@mui/material/styles';

const theme = createTheme();

const renderWithProviders = (component) => {
  return render(
    <BrowserRouter>
      <ThemeProvider theme={theme}>
        {component}
      </ThemeProvider>
    </BrowserRouter>
  );
};

const mockCourse = {
  id: 1,
  title: 'Java Programming Fundamentals',
  description: 'Learn Java programming from basics to advanced concepts',
  category: { name: 'Programming' },
  instructor: { fullName: 'John Doe' },
  price: 99.99,
  difficultyLevel: 'BEGINNER',
  thumbnailUrl: 'https://example.com/thumbnail.jpg',
  duration: 40,
  enrollmentCount: 150
};

describe('CourseCard Component', () => {
  test('renders course information correctly', () => {
    renderWithProviders(<CourseCard course={mockCourse} />);
    
    expect(screen.getByText('Java Programming Fundamentals')).toBeInTheDocument();
    expect(screen.getByText(/Learn Java programming/)).toBeInTheDocument();
    expect(screen.getByText('John Doe')).toBeInTheDocument();
    expect(screen.getByText('Programming')).toBeInTheDocument();
    expect(screen.getByText('$99.99')).toBeInTheDocument();
    expect(screen.getByText('BEGINNER')).toBeInTheDocument();
  });
  
  test('displays free course correctly', () => {
    const freeCourse = { ...mockCourse, price: 0 };
    renderWithProviders(<CourseCard course={freeCourse} />);
    
    expect(screen.getByText('Free')).toBeInTheDocument();
    expect(screen.queryByText('$0')).not.toBeInTheDocument();
  });
  
  test('handles enrollment button click', async () => {
    const onEnroll = jest.fn();
    renderWithProviders(
      <CourseCard course={mockCourse} onEnroll={onEnroll} showEnrollButton />
    );
    
    const enrollButton = screen.getByRole('button', { name: /enroll now/i });
    fireEvent.click(enrollButton);
    
    await waitFor(() => {
      expect(onEnroll).toHaveBeenCalledWith(mockCourse.id);
    });
  });
  
  test('shows enrollment count when provided', () => {
    renderWithProviders(<CourseCard course={mockCourse} />);
    
    expect(screen.getByText('150 students')).toBeInTheDocument();
  });
  
  test('navigates to course details on click', () => {
    renderWithProviders(<CourseCard course={mockCourse} />);
    
    const courseCard = screen.getByTestId('course-card');
    expect(courseCard).toHaveAttribute('href', `/courses/${mockCourse.id}`);
  });
  
  test('displays loading state', () => {
    renderWithProviders(<CourseCard course={mockCourse} loading />);
    
    expect(screen.getByTestId('course-card-skeleton')).toBeInTheDocument();
  });
});
```

#### Service Testing
```javascript
// src/services/courseService.test.js
import courseService from './courseService';
import axios from 'axios';

jest.mock('axios');
const mockedAxios = axios;

describe('Course Service', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });
  
  describe('getCourses', () => {
    test('should fetch courses successfully', async () => {
      const mockResponse = {
        data: {
          content: [
            { id: 1, title: 'Java Course' },
            { id: 2, title: 'Python Course' }
          ],
          totalElements: 2,
          totalPages: 1
        }
      };
      
      mockedAxios.get.mockResolvedValue(mockResponse);
      
      const result = await courseService.getCourses();
      
      expect(mockedAxios.get).toHaveBeenCalledWith('/api/courses', {
        params: { page: 0, size: 20 }
      });
      expect(result.data.content).toHaveLength(2);
      expect(result.data.content[0].title).toBe('Java Course');
    });
    
    test('should handle API error', async () => {
      const errorMessage = 'Network Error';
      mockedAxios.get.mockRejectedValue(new Error(errorMessage));
      
      await expect(courseService.getCourses()).rejects.toThrow(errorMessage);
    });
  });
  
  describe('enrollInCourse', () => {
    test('should enroll in course successfully', async () => {
      const mockResponse = {
        data: {
          id: 1,
          status: 'ACTIVE',
          enrollmentDate: '2023-01-01T00:00:00Z'
        }
      };
      
      mockedAxios.post.mockResolvedValue(mockResponse);
      
      const result = await courseService.enrollInCourse(1);
      
      expect(mockedAxios.post).toHaveBeenCalledWith('/api/courses/1/enroll');
      expect(result.data.status).toBe('ACTIVE');
    });
    
    test('should handle enrollment error', async () => {
      const errorResponse = {
        response: {
          status: 400,
          data: { message: 'Already enrolled' }
        }
      };
      
      mockedAxios.post.mockRejectedValue(errorResponse);
      
      await expect(courseService.enrollInCourse(1)).rejects.toMatchObject({
        response: { status: 400, data: { message: 'Already enrolled' } }
      });
    });
  });
});
```

#### Custom Hook Testing
```javascript
// src/hooks/useAuth.test.js
import { renderHook, act } from '@testing-library/react';
import useAuth from './useAuth';
import { AuthProvider } from '../contexts/AuthContext';

const wrapper = ({ children }) => <AuthProvider>{children}</AuthProvider>;

describe('useAuth Hook', () => {
  test('should initialize with no user', () => {
    const { result } = renderHook(() => useAuth(), { wrapper });
    
    expect(result.current.user).toBeNull();
    expect(result.current.isAuthenticated).toBe(false);
    expect(result.current.loading).toBe(false);
  });
  
  test('should login successfully', async () => {
    const { result } = renderHook(() => useAuth(), { wrapper });
    
    const mockUser = {
      id: 1,
      username: 'testuser',
      email: 'test@example.com',
      role: 'STUDENT'
    };
    
    // Mock localStorage
    const mockToken = 'mock-jwt-token';
    Storage.prototype.getItem = jest.fn(() => mockToken);
    Storage.prototype.setItem = jest.fn();
    
    await act(async () => {
      await result.current.login('test@example.com', 'password');
    });
    
    expect(result.current.isAuthenticated).toBe(true);
    expect(result.current.user).toMatchObject(mockUser);
    expect(localStorage.setItem).toHaveBeenCalledWith('token', mockToken);
  });
  
  test('should logout successfully', async () => {
    const { result } = renderHook(() => useAuth(), { wrapper });
    
    // Set initial authenticated state
    Storage.prototype.getItem = jest.fn(() => 'mock-token');
    Storage.prototype.removeItem = jest.fn();
    
    await act(async () => {
      result.current.logout();
    });
    
    expect(result.current.user).toBeNull();
    expect(result.current.isAuthenticated).toBe(false);
    expect(localStorage.removeItem).toHaveBeenCalledWith('token');
  });
});
```

---

## Integration Testing

### Spring Boot Integration Tests

#### Test Slice Configuration
```java
// src/test/java/com/edubook/integration/CourseIntegrationTest.java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Transactional
@AutoConfigureMockMvc
@DisplayName("Course Integration Tests")
class CourseIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private String instructorToken;
    private String studentToken;
    private String adminToken;
    
    @BeforeEach
    void setUp() {
        // Create test users
        User instructor = createUser("instructor", "instructor@test.com", Role.INSTRUCTOR);
        User student = createUser("student", "student@test.com", Role.STUDENT);
        User admin = createUser("admin", "admin@test.com", Role.ADMIN);
        
        // Generate JWT tokens
        instructorToken = jwtUtil.generateToken(instructor);
        studentToken = jwtUtil.generateToken(student);
        adminToken = jwtUtil.generateToken(admin);
        
        // Create test category
        Category category = Category.builder()
                .name("Programming")
                .description("Programming courses")
                .active(true)
                .build();
        categoryRepository.save(category);
    }
    
    @Nested
    @DisplayName("Course Creation Tests")
    class CourseCreationTests {
        
        @Test
        @DisplayName("Instructor should create course successfully")
        void instructorShouldCreateCourseSuccessfully() throws Exception {
            // Given
            CreateCourseRequest request = CreateCourseRequest.builder()
                    .title("Java Fundamentals")
                    .description("Learn Java programming")
                    .categoryId(1L)
                    .price(BigDecimal.valueOf(99.99))
                    .difficultyLevel(DifficultyLevel.BEGINNER)
                    .build();
            
            // When & Then
            mockMvc.perform(post("/api/courses")
                    .header("Authorization", "Bearer " + instructorToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.title").value("Java Fundamentals"))
                    .andExpect(jsonPath("$.price").value(99.99))
                    .andExpect(jsonPath("$.instructor.username").value("instructor"));
            
            // Verify in database
            Optional<Course> savedCourse = courseRepository.findByTitle("Java Fundamentals");
            assertThat(savedCourse).isPresent();
            assertThat(savedCourse.get().getInstructor().getUsername()).isEqualTo("instructor");
        }
        
        @Test
        @DisplayName("Student should not be able to create course")
        void studentShouldNotCreateCourse() throws Exception {
            // Given
            CreateCourseRequest request = CreateCourseRequest.builder()
                    .title("Unauthorized Course")
                    .description("This should not be created")
                    .categoryId(1L)
                    .build();
            
            // When & Then
            mockMvc.perform(post("/api/courses")
                    .header("Authorization", "Bearer " + studentToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
        
        @Test
        @DisplayName("Should validate required fields")
        void shouldValidateRequiredFields() throws Exception {
            // Given
            CreateCourseRequest invalidRequest = CreateCourseRequest.builder()
                    .description("Missing title")
                    .build();
            
            // When & Then
            mockMvc.perform(post("/api/courses")
                    .header("Authorization", "Bearer " + instructorToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.errors[*].field").value(hasItem("title")));
        }
    }
    
    @Nested
    @DisplayName("Course Enrollment Tests")
    class CourseEnrollmentTests {
        
        private Course testCourse;
        
        @BeforeEach
        void setUpCourse() {
            User instructor = userRepository.findByUsername("instructor").orElseThrow();
            Category category = categoryRepository.findByName("Programming").orElseThrow();
            
            testCourse = Course.builder()
                    .title("Test Course")
                    .description("Test Description")
                    .category(category)
                    .instructor(instructor)
                    .price(BigDecimal.valueOf(49.99))
                    .active(true)
                    .build();
            courseRepository.save(testCourse);
        }
        
        @Test
        @DisplayName("Student should enroll in course successfully")
        void studentShouldEnrollSuccessfully() throws Exception {
            // When & Then
            mockMvc.perform(post("/api/courses/{courseId}/enroll", testCourse.getId())
                    .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ACTIVE"))
                    .andExpect(jsonPath("$.courseTitle").value("Test Course"));
        }
        
        @Test
        @DisplayName("Should prevent duplicate enrollment")
        void shouldPreventDuplicateEnrollment() throws Exception {
            // First enrollment
            mockMvc.perform(post("/api/courses/{courseId}/enroll", testCourse.getId())
                    .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk());
            
            // Second enrollment attempt
            mockMvc.perform(post("/api/courses/{courseId}/enroll", testCourse.getId())
                    .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isBadRequest())
                    .andExpected(jsonPath("$.message").value("User is already enrolled in this course"));
        }
    }
    
    private User createUser(String username, String email, Role role) {
        User user = User.builder()
                .username(username)
                .email(email)
                .password("$2a$12$hashedPassword")
                .fullName("Test " + username)
                .role(role)
                .active(true)
                .build();
        return userRepository.save(user);
    }
}
```

#### Database Integration Tests with TestContainers
```java
// src/test/java/com/edubook/integration/DatabaseIntegrationTest.java
@SpringBootTest
@Testcontainers
@ActiveProfiles("test-containers")
class DatabaseIntegrationTest {
    
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("edubook_test")
            .withUsername("test")
            .withPassword("test");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    
    @Test
    @DisplayName("Should perform complex database operations")
    void shouldPerformComplexDatabaseOperations() {
        // Given - Create test data
        User instructor = User.builder()
                .username("instructor")
                .email("instructor@test.com")
                .password("password")
                .fullName("Test Instructor")
                .role(Role.INSTRUCTOR)
                .active(true)
                .build();
        userRepository.save(instructor);
        
        Course course = Course.builder()
                .title("Database Course")
                .description("Learn databases")
                .instructor(instructor)
                .price(BigDecimal.valueOf(199.99))
                .active(true)
                .build();
        courseRepository.save(course);
        
        User student = User.builder()
                .username("student")
                .email("student@test.com")
                .password("password")
                .fullName("Test Student")
                .role(Role.STUDENT)
                .active(true)
                .build();
        userRepository.save(student);
        
        // When - Enroll student
        Enrollment enrollment = Enrollment.builder()
                .user(student)
                .course(course)
                .status(EnrollmentStatus.ACTIVE)
                .progressPercentage(BigDecimal.ZERO)
                .build();
        enrollmentRepository.save(enrollment);
        
        // Then - Verify relationships
        Optional<Course> foundCourse = courseRepository.findById(course.getId());
        assertThat(foundCourse).isPresent();
        assertThat(foundCourse.get().getInstructor().getUsername()).isEqualTo("instructor");
        
        List<Enrollment> enrollments = enrollmentRepository.findByUserId(student.getId());
        assertThat(enrollments).hasSize(1);
        assertThat(enrollments.get(0).getCourse().getTitle()).isEqualTo("Database Course");
        
        // Test complex queries
        Long enrollmentCount = enrollmentRepository.countByCourseId(course.getId());
        assertThat(enrollmentCount).isEqualTo(1L);
        
        List<Course> instructorCourses = courseRepository.findByInstructorIdAndActiveTrue(instructor.getId());
        assertThat(instructorCourses).hasSize(1);
    }
}
```

---

## End-to-End Testing

### Cypress E2E Tests

#### Test Configuration
```javascript
// cypress.config.js
import { defineConfig } from 'cypress'

export default defineConfig({
  e2e: {
    baseUrl: 'http://localhost:3000',
    supportFile: 'cypress/support/e2e.js',
    specPattern: 'cypress/e2e/**/*.cy.{js,jsx,ts,tsx}',
    viewportWidth: 1280,
    viewportHeight: 720,
    video: true,
    screenshotOnRunFailure: true,
    defaultCommandTimeout: 10000,
    requestTimeout: 10000,
    responseTimeout: 10000,
    env: {
      apiUrl: 'http://localhost:8080/api'
    }
  }
})
```

#### Custom Commands
```javascript
// cypress/support/commands.js
Cypress.Commands.add('login', (username, password) => {
  cy.request({
    method: 'POST',
    url: `${Cypress.env('apiUrl')}/auth/login`,
    body: {
      username,
      password
    }
  }).then((response) => {
    window.localStorage.setItem('token', response.body.token);
    window.localStorage.setItem('user', JSON.stringify(response.body.user));
  });
});

Cypress.Commands.add('loginAsStudent', () => {
  cy.login('student@test.com', 'password123');
});

Cypress.Commands.add('loginAsInstructor', () => {
  cy.login('instructor@test.com', 'password123');
});

Cypress.Commands.add('loginAsAdmin', () => {
  cy.login('admin@test.com', 'password123');
});

Cypress.Commands.add('createCourse', (courseData) => {
  const token = window.localStorage.getItem('token');
  
  cy.request({
    method: 'POST',
    url: `${Cypress.env('apiUrl')}/courses`,
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: courseData
  });
});

Cypress.Commands.add('waitForPageLoad', () => {
  cy.get('[data-testid="loading"]', { timeout: 1000 }).should('not.exist');
});
```

#### Authentication Flow Tests
```javascript
// cypress/e2e/auth.cy.js
describe('Authentication Flow', () => {
  beforeEach(() => {
    cy.visit('/');
  });
  
  it('should login with valid credentials', () => {
    cy.get('[data-testid="login-button"]').click();
    
    cy.get('[data-testid="email-input"]').type('student@test.com');
    cy.get('[data-testid="password-input"]').type('password123');
    cy.get('[data-testid="submit-login"]').click();
    
    cy.waitForPageLoad();
    cy.url().should('eq', `${Cypress.config().baseUrl}/dashboard`);
    cy.get('[data-testid="user-menu"]').should('be.visible');
    cy.get('[data-testid="welcome-message"]').should('contain', 'Welcome, Student');
  });
  
  it('should show error with invalid credentials', () => {
    cy.get('[data-testid="login-button"]').click();
    
    cy.get('[data-testid="email-input"]').type('invalid@test.com');
    cy.get('[data-testid="password-input"]').type('wrongpassword');
    cy.get('[data-testid="submit-login"]').click();
    
    cy.get('[data-testid="error-message"]')
      .should('be.visible')
      .and('contain', 'Invalid credentials');
  });
  
  it('should register new user successfully', () => {
    cy.get('[data-testid="register-button"]').click();
    
    cy.get('[data-testid="fullname-input"]').type('New User');
    cy.get('[data-testid="username-input"]').type('newuser');
    cy.get('[data-testid="email-input"]').type('newuser@test.com');
    cy.get('[data-testid="password-input"]').type('password123');
    cy.get('[data-testid="confirm-password-input"]').type('password123');
    cy.get('[data-testid="submit-register"]').click();
    
    cy.waitForPageLoad();
    cy.url().should('eq', `${Cypress.config().baseUrl}/dashboard`);
  });
  
  it('should logout successfully', () => {
    cy.loginAsStudent();
    cy.visit('/dashboard');
    
    cy.get('[data-testid="user-menu"]').click();
    cy.get('[data-testid="logout-button"]').click();
    
    cy.url().should('eq', `${Cypress.config().baseUrl}/`);
    cy.get('[data-testid="login-button"]').should('be.visible');
  });
});
```

#### Course Management Flow
```javascript
// cypress/e2e/course-management.cy.js
describe('Course Management', () => {
  beforeEach(() => {
    cy.loginAsInstructor();
  });
  
  it('should create a new course', () => {
    cy.visit('/instructor/courses');
    
    cy.get('[data-testid="create-course-button"]').click();
    
    // Fill course form
    cy.get('[data-testid="course-title"]').type('Cypress Testing Course');
    cy.get('[data-testid="course-description"]').type('Learn automated testing with Cypress');
    cy.get('[data-testid="course-category"]').select('Programming');
    cy.get('[data-testid="course-price"]').type('99.99');
    cy.get('[data-testid="course-difficulty"]').select('Beginner');
    
    cy.get('[data-testid="submit-course"]').click();
    
    // Verify course was created
    cy.waitForPageLoad();
    cy.get('[data-testid="success-message"]')
      .should('be.visible')
      .and('contain', 'Course created successfully');
    
    cy.get('[data-testid="course-card"]')
      .should('contain', 'Cypress Testing Course')
      .and('contain', '$99.99');
  });
  
  it('should edit existing course', () => {
    // Create a course first
    cy.createCourse({
      title: 'Test Course to Edit',
      description: 'Original description',
      categoryId: 1,
      price: 49.99
    });
    
    cy.visit('/instructor/courses');
    cy.waitForPageLoad();
    
    cy.get('[data-testid="course-card"]')
      .contains('Test Course to Edit')
      .within(() => {
        cy.get('[data-testid="edit-course"]').click();
      });
    
    // Edit course details
    cy.get('[data-testid="course-title"]').clear().type('Updated Course Title');
    cy.get('[data-testid="course-price"]').clear().type('79.99');
    cy.get('[data-testid="submit-course"]').click();
    
    // Verify changes
    cy.waitForPageLoad();
    cy.get('[data-testid="course-card"]')
      .should('contain', 'Updated Course Title')
      .and('contain', '$79.99');
  });
});
```

#### Student Learning Journey
```javascript
// cypress/e2e/student-journey.cy.js
describe('Student Learning Journey', () => {
  beforeEach(() => {
    cy.loginAsStudent();
  });
  
  it('should complete full learning journey', () => {
    // Browse and enroll in course
    cy.visit('/courses');
    
    cy.get('[data-testid="course-search"]').type('Java');
    cy.get('[data-testid="search-button"]').click();
    
    cy.get('[data-testid="course-card"]').first().within(() => {
      cy.get('[data-testid="enroll-button"]').click();
    });
    
    // Confirm enrollment
    cy.get('[data-testid="confirm-enrollment"]').click();
    cy.waitForPageLoad();
    
    // Navigate to enrolled courses
    cy.visit('/dashboard');
    cy.get('[data-testid="my-courses-tab"]').click();
    
    // Start learning
    cy.get('[data-testid="course-card"]').first().within(() => {
      cy.get('[data-testid="continue-learning"]').click();
    });
    
    // Take a test
    cy.get('[data-testid="take-test-button"]').click();
    
    // Answer questions
    cy.get('[data-testid="question"]').should('be.visible');
    cy.get('[data-testid="option-1"]').click();
    cy.get('[data-testid="next-question"]').click();
    
    cy.get('[data-testid="option-2"]').click();
    cy.get('[data-testid="next-question"]').click();
    
    // Submit test
    cy.get('[data-testid="submit-test"]').click();
    cy.get('[data-testid="confirm-submit"]').click();
    
    // View results
    cy.waitForPageLoad();
    cy.get('[data-testid="test-score"]').should('be.visible');
    cy.get('[data-testid="test-percentage"]').should('contain', '%');
  });
  
  it('should track progress correctly', () => {
    cy.visit('/dashboard');
    
    // Check initial progress
    cy.get('[data-testid="progress-card"]').should('contain', 'Continue Learning');
    
    // Complete some activities
    cy.get('[data-testid="course-card"]').first().click();
    cy.get('[data-testid="lesson-1"]').click();
    cy.get('[data-testid="mark-complete"]').click();
    
    // Return to dashboard
    cy.visit('/dashboard');
    
    // Verify progress updated
    cy.get('[data-testid="progress-bar"]').should('have.attr', 'aria-valuenow').and('not.equal', '0');
  });
});
```

---

## API Testing

### REST API Testing with RestAssured

#### API Test Configuration
```java
// src/test/java/com/edubook/api/ApiTestBase.java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class ApiTestBase {
    
    @LocalServerPort
    protected int port;
    
    @Autowired
    protected JwtUtil jwtUtil;
    
    @Autowired
    protected UserRepository userRepository;
    
    protected RequestSpecification requestSpec;
    protected String baseUrl;
    
    @BeforeEach
    void setUpApi() {
        baseUrl = "http://localhost:" + port + "/api";
        
        requestSpec = given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
        
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
    
    protected String getAuthToken(String username, Role role) {
        User user = User.builder()
                .username(username)
                .email(username + "@test.com")
                .password("password")
                .fullName("Test User")
                .role(role)
                .active(true)
                .build();
                
        return jwtUtil.generateToken(user);
    }
}
```

#### Course API Tests
```java
// src/test/java/com/edubook/api/CourseApiTest.java
class CourseApiTest extends ApiTestBase {
    
    @Test
    @DisplayName("GET /courses should return courses with pagination")
    void shouldReturnCoursesWithPagination() {
        given(requestSpec)
        .when()
            .get("/courses")
        .then()
            .statusCode(200)
            .body("content", hasSize(greaterThanOrEqualTo(0)))
            .body("totalElements", notNullValue())
            .body("totalPages", notNullValue())
            .body("pageable", notNullValue());
    }
    
    @Test
    @DisplayName("GET /courses/{id} should return course details")
    void shouldReturnCourseDetails() {
        // Create test course first
        Long courseId = createTestCourse();
        
        given(requestSpec)
        .when()
            .get("/courses/{id}", courseId)
        .then()
            .statusCode(200)
            .body("id", equalTo(courseId.intValue()))
            .body("title", notNullValue())
            .body("description", notNullValue())
            .body("instructor", notNullValue())
            .body("category", notNullValue());
    }
    
    @Test
    @DisplayName("POST /courses should create course with instructor token")
    void shouldCreateCourseWithInstructorToken() {
        String token = getAuthToken("instructor", Role.INSTRUCTOR);
        
        CreateCourseRequest request = CreateCourseRequest.builder()
                .title("API Test Course")
                .description("Course created via API test")
                .categoryId(1L)
                .price(BigDecimal.valueOf(99.99))
                .difficultyLevel(DifficultyLevel.BEGINNER)
                .build();
        
        given(requestSpec)
            .header("Authorization", "Bearer " + token)
            .body(request)
        .when()
            .post("/courses")
        .then()
            .statusCode(201)
            .body("title", equalTo("API Test Course"))
            .body("price", equalTo(99.99f))
            .body("instructor.username", equalTo("instructor"));
    }
    
    @Test
    @DisplayName("POST /courses should return 403 for student token")
    void shouldReturn403ForStudentToken() {
        String token = getAuthToken("student", Role.STUDENT);
        
        CreateCourseRequest request = CreateCourseRequest.builder()
                .title("Unauthorized Course")
                .build();
        
        given(requestSpec)
            .header("Authorization", "Bearer " + token)
            .body(request)
        .when()
            .post("/courses")
        .then()
            .statusCode(403);
    }
    
    @Test
    @DisplayName("POST /courses/{id}/enroll should enroll student")
    void shouldEnrollStudent() {
        Long courseId = createTestCourse();
        String token = getAuthToken("student", Role.STUDENT);
        
        given(requestSpec)
            .header("Authorization", "Bearer " + token)
        .when()
            .post("/courses/{id}/enroll", courseId)
        .then()
            .statusCode(200)
            .body("status", equalTo("ACTIVE"))
            .body("courseId", equalTo(courseId.intValue()));
    }
    
    @Test
    @DisplayName("Should validate course creation request")
    void shouldValidateCourseCreationRequest() {
        String token = getAuthToken("instructor", Role.INSTRUCTOR);
        
        // Invalid request - missing required fields
        Map<String, Object> invalidRequest = Map.of(
                "description", "Missing title and category"
        );
        
        given(requestSpec)
            .header("Authorization", "Bearer " + token)
            .body(invalidRequest)
        .when()
            .post("/courses")
        .then()
            .statusCode(400)
            .body("errors", hasSize(greaterThan(0)))
            .body("errors.field", hasItems("title", "categoryId"));
    }
    
    private Long createTestCourse() {
        // Implementation to create test course and return ID
        return 1L;
    }
}
```

### Postman/Newman API Testing

#### Postman Collection Example
```json
{
  "info": {
    "name": "EduBook API Tests",
    "description": "Comprehensive API tests for EduBook platform",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "auth": {
    "type": "bearer",
    "bearer": [
      {
        "key": "token",
        "value": "{{authToken}}",
        "type": "string"
      }
    ]
  },
  "event": [
    {
      "listen": "prerequest",
      "script": {
        "exec": [
          "// Set base URL",
          "pm.environment.set('baseUrl', 'http://localhost:8080/api');"
        ]
      }
    }
  ],
  "item": [
    {
      "name": "Authentication",
      "item": [
        {
          "name": "Login",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test('Status code is 200', function () {",
                  "    pm.response.to.have.status(200);",
                  "});",
                  "",
                  "pm.test('Response has token', function () {",
                  "    const responseJson = pm.response.json();",
                  "    pm.expect(responseJson).to.have.property('token');",
                  "    pm.environment.set('authToken', responseJson.token);",
                  "});",
                  "",
                  "pm.test('Response has user info', function () {",
                  "    const responseJson = pm.response.json();",
                  "    pm.expect(responseJson).to.have.property('user');",
                  "    pm.expect(responseJson.user).to.have.property('username');",
                  "    pm.expect(responseJson.user).to.have.property('role');",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"username\": \"instructor@test.com\",\n    \"password\": \"password123\"\n}"
            },
            "url": {
              "raw": "{{baseUrl}}/auth/login",
              "host": ["{{baseUrl}}"],
              "path": ["auth", "login"]
            }
          }
        }
      ]
    },
    {
      "name": "Courses",
      "item": [
        {
          "name": "Get Courses",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test('Status code is 200', function () {",
                  "    pm.response.to.have.status(200);",
                  "});",
                  "",
                  "pm.test('Response has pagination info', function () {",
                  "    const responseJson = pm.response.json();",
                  "    pm.expect(responseJson).to.have.property('content');",
                  "    pm.expect(responseJson).to.have.property('totalElements');",
                  "    pm.expect(responseJson).to.have.property('totalPages');",
                  "});",
                  "",
                  "pm.test('Courses have required fields', function () {",
                  "    const responseJson = pm.response.json();",
                  "    if (responseJson.content.length > 0) {",
                  "        const course = responseJson.content[0];",
                  "        pm.expect(course).to.have.property('id');",
                  "        pm.expect(course).to.have.property('title');",
                  "        pm.expect(course).to.have.property('instructor');",
                  "    }",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/courses?page=0&size=10",
              "host": ["{{baseUrl}}"],
              "path": ["courses"],
              "query": [
                {
                  "key": "page",
                  "value": "0"
                },
                {
                  "key": "size", 
                  "value": "10"
                }
              ]
            }
          }
        },
        {
          "name": "Create Course",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test('Status code is 201', function () {",
                  "    pm.response.to.have.status(201);",
                  "});",
                  "",
                  "pm.test('Course created with correct data', function () {",
                  "    const responseJson = pm.response.json();",
                  "    pm.expect(responseJson.title).to.equal('API Test Course');",
                  "    pm.expect(responseJson.price).to.equal(99.99);",
                  "    pm.environment.set('courseId', responseJson.id);",
                  "});"
                ]
              }
            }
          ],
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n    \"title\": \"API Test Course\",\n    \"description\": \"Course for API testing\",\n    \"categoryId\": 1,\n    \"price\": 99.99,\n    \"difficultyLevel\": \"BEGINNER\"\n}"
            },
            "url": {
              "raw": "{{baseUrl}}/courses",
              "host": ["{{baseUrl}}"],
              "path": ["courses"]
            }
          }
        }
      ]
    }
  ]
}
```

---

This comprehensive testing guide provides detailed examples and best practices for testing the EduBook platform at all levels, from unit tests to end-to-end scenarios. The guide covers both backend and frontend testing strategies with practical, production-ready test implementations.