# EduBook System Architecture

## Table of Contents
1. [Overview](#overview)
2. [System Components](#system-components)
3. [Architecture Patterns](#architecture-patterns)
4. [Data Flow](#data-flow)
5. [Security Architecture](#security-architecture)
6. [Technology Stack](#technology-stack)
7. [Database Design](#database-design)
8. [API Design](#api-design)
9. [Frontend Architecture](#frontend-architecture)
10. [Deployment Architecture](#deployment-architecture)
11. [Scalability Considerations](#scalability-considerations)
12. [Performance Optimization](#performance-optimization)

---

## Overview

EduBook is a modern educational platform built using a microservices-oriented approach with a clear separation between frontend and backend components. The system follows industry best practices for security, scalability, and maintainability.

### High-Level Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Browser   │    │  Mobile App     │    │  Admin Panel    │
│   (React SPA)   │    │  (Future)       │    │   (React)       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │  Load Balancer  │
                    │    (Nginx)      │
                    └─────────────────┘
                                 │
                    ┌─────────────────┐
                    │  API Gateway    │
                    │  (Spring Boot)  │
                    └─────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │                       │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  Course Service │    │  User Service   │    │  Test Service   │
│                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │    Database     │
                    │   (H2/MySQL)    │
                    └─────────────────┘
```

### Key Architectural Principles

1. **Separation of Concerns**: Clear boundaries between presentation, business logic, and data layers
2. **Modularity**: Loosely coupled, highly cohesive components
3. **Scalability**: Horizontal scaling capabilities for individual services
4. **Security**: Defense-in-depth security approach
5. **Maintainability**: Clean code practices and comprehensive documentation
6. **Testability**: Extensive unit and integration testing capabilities

---

## System Components

### 1. Frontend Layer

#### React Single Page Application (SPA)
- **Location**: `edubook-frontend/`
- **Technology**: React 18, Material-UI, React Router
- **Responsibilities**:
  - User interface rendering
  - Client-side routing
  - State management
  - API communication
  - Form validation
  - Real-time updates

#### Key Frontend Components
```
src/
├── components/
│   ├── common/          # Reusable UI components
│   ├── auth/           # Authentication components
│   ├── courses/        # Course-related components
│   ├── tests/          # Test-taking components
│   ├── profile/        # User profile components
│   └── admin/          # Administrative components
├── services/           # API service layer
├── utils/              # Utility functions
├── contexts/           # React contexts
└── assets/             # Static assets
```

### 2. Backend Layer

#### Spring Boot Application
- **Location**: `edubook-backend/`
- **Technology**: Spring Boot 2.7.18, Spring Security, Spring Data JPA
- **Responsibilities**:
  - Business logic processing
  - Data persistence
  - Authentication and authorization
  - API endpoint management
  - File upload handling
  - Email notifications

#### Backend Package Structure
```
src/main/java/com/edubook/
├── config/             # Configuration classes
├── controller/         # REST controllers
├── service/            # Business logic services
├── repository/         # Data access layer
├── entity/             # JPA entities
├── dto/                # Data transfer objects
├── security/           # Security configuration
├── exception/          # Exception handling
└── util/               # Utility classes
```

### 3. Data Layer

#### Database Management
- **Development**: H2 in-memory database
- **Production**: MySQL 8.0 or PostgreSQL
- **ORM**: Spring Data JPA with Hibernate
- **Connection Pooling**: HikariCP

#### Caching Layer
- **Technology**: Redis (optional)
- **Purpose**: Session storage, frequently accessed data
- **Implementation**: Spring Cache abstraction

---

## Architecture Patterns

### 1. Model-View-Controller (MVC)

#### Backend MVC Implementation
```java
// Controller Layer
@RestController
@RequestMapping("/api/courses")
public class CourseController {
    @Autowired
    private CourseService courseService;
    
    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }
}

// Service Layer (Business Logic)
@Service
@Transactional
public class CourseService {
    @Autowired
    private CourseRepository courseRepository;
    
    public CourseDto getCourseById(Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new CourseNotFoundException(id));
        return CourseMapper.toDto(course);
    }
}

// Repository Layer (Data Access)
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByCategoryId(Long categoryId);
    List<Course> findByInstructorId(Long instructorId);
}
```

#### Frontend Component Architecture
```jsx
// Container Component (Smart Component)
const CoursePage = () => {
    const [course, setCourse] = useState(null);
    const { id } = useParams();
    
    useEffect(() => {
        CourseService.getCourse(id)
            .then(setCourse)
            .catch(handleError);
    }, [id]);
    
    return <CourseDetails course={course} />;
};

// Presentational Component (Dumb Component)
const CourseDetails = ({ course }) => {
    if (!course) return <Loading />;
    
    return (
        <Card>
            <CardContent>
                <Typography variant="h4">{course.title}</Typography>
                <Typography variant="body1">{course.description}</Typography>
            </CardContent>
        </Card>
    );
};
```

### 2. Repository Pattern

```java
// Generic Repository Interface
public interface BaseRepository<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void deleteById(ID id);
}

// Specific Repository Implementation
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    List<User> findByRole(UserRole role);
    
    @Query("SELECT u FROM User u WHERE u.active = true AND u.lastLogin > :date")
    List<User> findActiveUsersSince(@Param("date") LocalDateTime date);
}
```

### 3. Data Transfer Object (DTO) Pattern

```java
// Entity (Internal representation)
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password; // Sensitive data
    
    // ... other fields
}

// DTO (External representation)
public class UserDto {
    private Long id;
    private String email;
    private String fullName;
    private UserRole role;
    // No password field - security consideration
    
    // ... getters and setters
}

// Mapper (Conversion logic)
@Component
public class UserMapper {
    public static UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());
        return dto;
    }
}
```

### 4. Service Layer Pattern

```java
@Service
@Transactional
public class CourseServiceImpl implements CourseService {
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Override
    public CourseDto createCourse(CreateCourseRequest request) {
        // Validation
        validateCourseData(request);
        
        // Business logic
        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setInstructor(getCurrentUser());
        course.setCreatedDate(LocalDateTime.now());
        
        // Persistence
        Course savedCourse = courseRepository.save(course);
        
        // Side effects
        notificationService.notifyCourseCreated(savedCourse);
        
        // Return result
        return CourseMapper.toDto(savedCourse);
    }
}
```

---

## Data Flow

### 1. Request Processing Flow

```
1. Client Request
   ↓
2. Nginx (Load Balancer)
   ↓
3. Spring Boot Application
   ↓
4. Security Filter Chain
   ↓ (if authenticated)
5. Controller Layer
   ↓
6. Service Layer (Business Logic)
   ↓
7. Repository Layer (Data Access)
   ↓
8. Database
   ↓
9. Response back through layers
   ↓
10. JSON Response to Client
```

### 2. Authentication Flow

```
1. User Login Request
   ↓
2. AuthController.login()
   ↓
3. AuthService.authenticate()
   ↓
4. UserDetailsService.loadUserByUsername()
   ↓
5. Password validation
   ↓ (if valid)
6. JWT Token generation
   ↓
7. Token returned to client
   ↓
8. Client stores token
   ↓
9. Subsequent requests include token in Authorization header
   ↓
10. JwtAuthenticationFilter validates token
```

### 3. Test Taking Flow

```
1. Student starts test
   ↓
2. Frontend loads test questions
   ↓
3. Timer starts on client side
   ↓
4. Student answers questions
   ↓ (periodic auto-save)
5. Answers saved to backend
   ↓
6. Test submission
   ↓
7. Backend calculates score
   ↓
8. Results saved to database
   ↓
9. Results displayed to student
```

---

## Security Architecture

### 1. Authentication & Authorization

#### JWT-Based Authentication
```java
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/courses/**").hasAnyRole("USER", "INSTRUCTOR", "ADMIN")
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
    }
}
```

#### Role-Based Access Control (RBAC)
- **STUDENT**: Can view courses, take tests, view own results
- **INSTRUCTOR**: Can create/edit courses, create tests, view student results
- **ADMIN**: Full system access, user management, system configuration

### 2. Data Protection

#### Sensitive Data Handling
```java
@Entity
public class User {
    @Column(nullable = false)
    @JsonIgnore // Never serialize password
    private String password;
    
    // Password is always hashed before storage
    public void setPassword(String plainPassword) {
        this.password = passwordEncoder.encode(plainPassword);
    }
}
```

#### Input Validation
```java
@RestController
@Validated
public class UserController {
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
        @Valid @RequestBody RegisterRequest request) {
        // Validation annotations ensure data integrity
        return userService.registerUser(request);
    }
}

public class RegisterRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}
```

### 3. Security Headers

```java
@Configuration
public class SecurityHeadersConfig {
    
    @Bean
    public FilterRegistrationBean<SecurityHeadersFilter> securityHeadersFilter() {
        FilterRegistrationBean<SecurityHeadersFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SecurityHeadersFilter());
        registration.addUrlPatterns("/*");
        return registration;
    }
}

public class SecurityHeadersFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Security headers
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "DENY");
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
        httpResponse.setHeader("Referrer-Policy", "no-referrer-when-downgrade");
        
        chain.doFilter(request, response);
    }
}
```

---

## Technology Stack

### Backend Technologies

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Framework | Spring Boot | 2.7.18 | Main application framework |
| Security | Spring Security | 5.7.x | Authentication & authorization |
| Data Access | Spring Data JPA | 2.7.x | ORM and data access |
| Database | H2 Database | 2.1.x | Development database |
| Database | MySQL | 8.0+ | Production database |
| Build Tool | Maven | 3.8+ | Dependency management |
| Java Version | OpenJDK | 11+ | Runtime environment |
| Testing | JUnit | 5.8+ | Unit testing |
| Testing | Mockito | 4.6+ | Mocking framework |
| Documentation | SpringDoc | 1.6+ | API documentation |

### Frontend Technologies

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Framework | React | 18.2+ | UI framework |
| UI Library | Material-UI | 5.10+ | Component library |
| Routing | React Router | 6.4+ | Client-side routing |
| HTTP Client | Axios | 0.27+ | API communication |
| Build Tool | Create React App | 5.0+ | Build and development |
| Package Manager | npm | 8.0+ | Dependency management |
| Testing | Jest | 27.5+ | Testing framework |
| Testing | React Testing Library | 13.4+ | Component testing |

### Development & Deployment

| Component | Technology | Purpose |
|-----------|------------|---------|
| IDE | VS Code / IntelliJ | Development environment |
| Version Control | Git | Source code management |
| CI/CD | GitHub Actions | Continuous integration |
| Containerization | Docker | Application packaging |
| Web Server | Nginx | Reverse proxy & static files |
| Process Manager | PM2 | Node.js process management |
| Monitoring | Prometheus | Metrics collection |
| Visualization | Grafana | Metrics dashboard |
| Logging | ELK Stack | Log aggregation |

---

## Database Design

### Entity Relationship Diagram

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    User     │    │  Category   │    │   Course    │
├─────────────┤    ├─────────────┤    ├─────────────┤
│ id (PK)     │    │ id (PK)     │    │ id (PK)     │
│ email       │    │ name        │    │ title       │
│ username    │    │ description │    │ description │
│ password    │    └─────────────┘    │ categoryId  │◄─┐
│ fullName    │                       │ instructorId│◄─┼─┐
│ role        │                       │ price       │  │ │
│ active      │                       │ duration    │  │ │
│ createdDate │                       │ level       │  │ │
└─────────────┘                       │ createdDate │  │ │
       │                              └─────────────┘  │ │
       └─────────────────────────────────────────────────┘ │
                                                          │
┌─────────────┐    ┌─────────────┐    ┌─────────────┐    │
│ Enrollment  │    │    Test     │    │  Question   │    │
├─────────────┤    ├─────────────┤    ├─────────────┤    │
│ id (PK)     │    │ id (PK)     │    │ id (PK)     │    │
│ userId      │◄─┐ │ title       │    │ questionText│    │
│ courseId    │◄─┼─│ description │    │ type        │    │
│ enrollDate  │  │ │ courseId    │◄───│ testId      │    │
│ status      │  │ │ duration    │    │ correctAns  │    │
└─────────────┘  │ │ totalMarks  │    │ options     │    │
                 │ │ createdDate │    │ marks       │    │
                 │ └─────────────┘    └─────────────┘    │
                 │                                       │
                 │ ┌─────────────┐    ┌─────────────┐    │
                 │ │ TestResult  │    │ UserAnswer  │    │
                 │ ├─────────────┤    ├─────────────┤    │
                 │ │ id (PK)     │    │ id (PK)     │    │
                 └─│ userId      │    │ userId      │◄───┘
                   │ testId      │    │ questionId  │
                   │ score       │    │ testResultId│
                   │ totalMarks  │    │ selectedAns │
                   │ percentage  │    │ isCorrect   │
                   │ startTime   │    │ timeSpent   │
                   │ endTime     │    └─────────────┘
                   │ status      │
                   └─────────────┘
```

### Database Schema

#### Core Tables

```sql
-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    profile_image_url VARCHAR(500),
    phone_number VARCHAR(20),
    date_of_birth DATE,
    bio TEXT,
    
    INDEX idx_email (email),
    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_created_date (created_date)
);

-- Categories table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(100),
    color VARCHAR(7),
    sort_order INT DEFAULT 0,
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_name (name),
    INDEX idx_sort_order (sort_order)
);

-- Courses table
CREATE TABLE courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(300) NOT NULL,
    description TEXT,
    category_id BIGINT NOT NULL,
    instructor_id BIGINT NOT NULL,
    price DECIMAL(10,2) DEFAULT 0.00,
    duration_hours INT,
    difficulty_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') DEFAULT 'BEGINNER',
    thumbnail_url VARCHAR(500),
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    FOREIGN KEY (instructor_id) REFERENCES users(id) ON DELETE RESTRICT,
    
    INDEX idx_title (title),
    INDEX idx_category (category_id),
    INDEX idx_instructor (instructor_id),
    INDEX idx_created_date (created_date),
    INDEX idx_active (active)
);

-- Tests table
CREATE TABLE tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(300) NOT NULL,
    description TEXT,
    course_id BIGINT NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 60,
    total_marks INT NOT NULL DEFAULT 100,
    passing_marks INT NOT NULL DEFAULT 60,
    max_attempts INT DEFAULT 3,
    shuffle_questions BOOLEAN DEFAULT true,
    show_results BOOLEAN DEFAULT true,
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    
    INDEX idx_course (course_id),
    INDEX idx_title (title),
    INDEX idx_active (active)
);

-- Questions table
CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_type ENUM('MULTIPLE_CHOICE', 'TRUE_FALSE', 'SHORT_ANSWER') DEFAULT 'MULTIPLE_CHOICE',
    options JSON,
    correct_answer VARCHAR(500) NOT NULL,
    marks INT NOT NULL DEFAULT 1,
    explanation TEXT,
    difficulty_level ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
    sort_order INT DEFAULT 0,
    active BOOLEAN DEFAULT true,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE,
    
    INDEX idx_test (test_id),
    INDEX idx_type (question_type),
    INDEX idx_difficulty (difficulty_level),
    INDEX idx_sort_order (sort_order)
);
```

### Database Optimization

#### Indexing Strategy
```sql
-- Performance indexes
CREATE INDEX idx_users_email_active ON users(email, active);
CREATE INDEX idx_courses_category_active ON courses(category_id, active);
CREATE INDEX idx_test_results_user_test ON test_results(user_id, test_id);
CREATE INDEX idx_enrollments_user_status ON enrollments(user_id, status);

-- Composite indexes for common queries
CREATE INDEX idx_courses_instructor_category ON courses(instructor_id, category_id);
CREATE INDEX idx_questions_test_active ON questions(test_id, active);
CREATE INDEX idx_test_results_score_date ON test_results(score, created_date);
```

#### Query Optimization Examples
```sql
-- Optimized course search query
SELECT c.*, cat.name as category_name, u.full_name as instructor_name
FROM courses c
JOIN categories cat ON c.category_id = cat.id
JOIN users u ON c.instructor_id = u.id
WHERE c.active = true 
  AND cat.active = true 
  AND u.active = true
  AND (c.title LIKE ? OR c.description LIKE ?)
ORDER BY c.created_date DESC
LIMIT ? OFFSET ?;

-- Optimized test results query with pagination
SELECT tr.*, t.title as test_title, c.title as course_title
FROM test_results tr
JOIN tests t ON tr.test_id = t.id
JOIN courses c ON t.course_id = c.id
WHERE tr.user_id = ?
ORDER BY tr.created_date DESC
LIMIT ? OFFSET ?;
```

---

## API Design

### RESTful API Principles

#### Resource Naming Conventions
```
GET    /api/courses              # List all courses
GET    /api/courses/{id}         # Get specific course
POST   /api/courses              # Create new course
PUT    /api/courses/{id}         # Update entire course
PATCH  /api/courses/{id}         # Partial course update
DELETE /api/courses/{id}         # Delete course

GET    /api/courses/{id}/tests   # List course tests
POST   /api/courses/{id}/tests   # Create test for course
```

#### HTTP Status Codes
- **200 OK**: Successful GET, PUT, PATCH requests
- **201 Created**: Successful POST requests
- **204 No Content**: Successful DELETE requests
- **400 Bad Request**: Invalid request data
- **401 Unauthorized**: Missing or invalid authentication
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource conflict (duplicate email, etc.)
- **422 Unprocessable Entity**: Validation errors
- **500 Internal Server Error**: Server errors

#### API Response Format
```json
{
  "success": true,
  "data": {
    "id": 1,
    "title": "Java Programming Fundamentals",
    "description": "Learn Java from basics"
  },
  "message": "Course retrieved successfully",
  "timestamp": "2025-10-26T10:30:00Z"
}

// Error response format
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input data",
    "details": [
      {
        "field": "email",
        "message": "Email is required"
      }
    ]
  },
  "timestamp": "2025-10-26T10:30:00Z"
}
```

### API Documentation

#### OpenAPI/Swagger Integration
```java
@Configuration
@EnableOpenApi
public class OpenApiConfig {
    
    @Bean
    public OpenAPI eduBookOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("EduBook API")
                .description("Educational Platform REST API")
                .version("1.0.0")
                .contact(new Contact()
                    .name("EduBook Team")
                    .email("support@edubook.com")))
            .addSecurityItem(new SecurityRequirement().addList("JWT"))
            .components(new Components()
                .addSecuritySchemes("JWT", new SecurityScheme()
                    .name("JWT")
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
```

#### Controller Documentation
```java
@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Course management operations")
public class CourseController {
    
    @Operation(
        summary = "Get course by ID",
        description = "Retrieves a specific course by its unique identifier"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Course found"),
        @ApiResponse(responseCode = "404", description = "Course not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourse(
        @Parameter(description = "Course ID", example = "1")
        @PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }
}
```

---

## Frontend Architecture

### Component Hierarchy

```
App
├── Router
├── AuthProvider
├── ThemeProvider
└── Layout
    ├── Header
    │   ├── Navigation
    │   ├── UserMenu
    │   └── NotificationBadge
    ├── Sidebar (Admin/Instructor)
    ├── Main Content
    │   ├── Dashboard
    │   ├── Courses
    │   │   ├── CourseList
    │   │   ├── CourseCard
    │   │   └── CourseDetails
    │   ├── Tests
    │   │   ├── TestList
    │   │   ├── TestTaking
    │   │   └── TestResults
    │   ├── Profile
    │   │   ├── PersonalInfo
    │   │   ├── Security
    │   │   └── Preferences
    │   └── Admin
    │       ├── UserManagement
    │       ├── CourseManagement
    │       └── Analytics
    └── Footer
```

### State Management

#### React Context for Global State
```jsx
// AuthContext for authentication state
export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    
    const login = async (credentials) => {
        const response = await AuthService.login(credentials);
        setUser(response.user);
        localStorage.setItem('token', response.token);
    };
    
    const logout = () => {
        setUser(null);
        localStorage.removeItem('token');
    };
    
    return (
        <AuthContext.Provider value={{ user, login, logout, loading }}>
            {children}
        </AuthContext.Provider>
    );
};
```

#### Local Component State
```jsx
// Test taking component with complex state
const TestTaking = ({ testId }) => {
    const [test, setTest] = useState(null);
    const [currentQuestion, setCurrentQuestion] = useState(0);
    const [answers, setAnswers] = useState({});
    const [timeRemaining, setTimeRemaining] = useState(0);
    const [isSubmitting, setIsSubmitting] = useState(false);
    
    // Timer effect
    useEffect(() => {
        const timer = setInterval(() => {
            setTimeRemaining(prev => {
                if (prev <= 1) {
                    submitTest();
                    return 0;
                }
                return prev - 1;
            });
        }, 1000);
        
        return () => clearInterval(timer);
    }, []);
    
    // Auto-save answers
    useEffect(() => {
        const saveAnswers = debounce(() => {
            TestService.saveAnswers(testId, answers);
        }, 2000);
        
        saveAnswers();
    }, [answers]);
};
```

### Routing Strategy

```jsx
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';

const App = () => {
    return (
        <BrowserRouter>
            <AuthProvider>
                <Routes>
                    {/* Public routes */}
                    <Route path="/login" element={<Login />} />
                    <Route path="/register" element={<Register />} />
                    
                    {/* Protected routes */}
                    <Route path="/" element={<ProtectedRoute />}>
                        <Route index element={<Dashboard />} />
                        <Route path="courses" element={<Courses />} />
                        <Route path="courses/:id" element={<CourseDetails />} />
                        <Route path="tests/:id/take" element={<TestTaking />} />
                        <Route path="profile" element={<Profile />} />
                        
                        {/* Admin routes */}
                        <Route path="admin" element={<AdminRoute />}>
                            <Route index element={<AdminDashboard />} />
                            <Route path="users" element={<UserManagement />} />
                            <Route path="courses" element={<CourseManagement />} />
                        </Route>
                    </Route>
                    
                    <Route path="*" element={<Navigate to="/" />} />
                </Routes>
            </AuthProvider>
        </BrowserRouter>
    );
};
```

---

## Deployment Architecture

### Production Environment

```
Internet
    │
┌───▼───┐
│  CDN  │ (Static Assets)
└───────┘
    │
┌───▼───┐
│  WAF  │ (Web Application Firewall)
└───────┘
    │
┌───▼───┐
│  LB   │ (Load Balancer)
└───┬───┘
    │
┌───▼───┐    ┌─────────┐
│ Web 1 │    │ Web 2   │ (Multiple instances)
└───┬───┘    └────┬────┘
    │             │
    └─────┬───────┘
          │
    ┌─────▼─────┐
    │    DB     │ (Master-Slave)
    └───────────┘
```

### Container Architecture

```dockerfile
# Multi-stage Docker build
FROM openjdk:11-jre-slim as backend
COPY target/edubook-backend.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]

FROM node:18-alpine as frontend-build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine as frontend
COPY --from=frontend-build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
```

### Kubernetes Deployment

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: edubook-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: edubook-backend
  template:
    metadata:
      labels:
        app: edubook-backend
    spec:
      containers:
      - name: backend
        image: edubook/backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: host
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
---
apiVersion: v1
kind: Service
metadata:
  name: edubook-backend-service
spec:
  selector:
    app: edubook-backend
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
  type: ClusterIP
```

---

## Scalability Considerations

### Horizontal Scaling

#### Application Tier Scaling
```yaml
# Auto-scaling configuration
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: edubook-backend-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: edubook-backend
  minReplicas: 2
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
```

#### Database Scaling
```sql
-- Read replicas for scaling read operations
-- Master database (write operations)
CREATE DATABASE edubook_master;

-- Slave databases (read operations)
CREATE DATABASE edubook_slave_1;
CREATE DATABASE edubook_slave_2;

-- Application configuration for read/write splitting
spring.datasource.master.url=jdbc:mysql://master-db:3306/edubook
spring.datasource.slave.url=jdbc:mysql://slave-db:3306/edubook
```

### Caching Strategy

#### Multi-Level Caching
```java
@Service
public class CourseService {
    
    @Cacheable(value = "courses", key = "#id")
    public CourseDto getCourseById(Long id) {
        // Database query only if not in cache
        return courseRepository.findById(id)
            .map(CourseMapper::toDto)
            .orElseThrow(() -> new CourseNotFoundException(id));
    }
    
    @Cacheable(value = "popularCourses")
    public List<CourseDto> getPopularCourses() {
        return courseRepository.findTop10ByOrderByEnrollmentCountDesc()
            .stream()
            .map(CourseMapper::toDto)
            .collect(Collectors.toList());
    }
    
    @CacheEvict(value = "courses", key = "#courseDto.id")
    public CourseDto updateCourse(CourseDto courseDto) {
        // Cache is cleared after update
        Course course = courseRepository.save(CourseMapper.toEntity(courseDto));
        return CourseMapper.toDto(course);
    }
}
```

### Performance Monitoring

#### Application Metrics
```java
@Component
public class MetricsConfiguration {
    
    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }
    
    @Bean
    public CountedAspect countedAspect(MeterRegistry registry) {
        return new CountedAspect(registry);
    }
}

@Service
public class CourseService {
    
    @Timed(name = "course.service.getCourse", description = "Time taken to get course")
    @Counted(name = "course.service.getCourse.calls", description = "Number of calls to get course")
    public CourseDto getCourseById(Long id) {
        // Method implementation
    }
}
```

---

## Performance Optimization

### Database Optimization

#### Connection Pooling
```properties
# HikariCP configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.leak-detection-threshold=60000
```

#### Query Optimization
```java
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    // Use @Query for complex queries
    @Query("SELECT c FROM Course c " +
           "JOIN FETCH c.category " +
           "JOIN FETCH c.instructor " +
           "WHERE c.active = true")
    List<Course> findAllActiveCoursesWithDetails();
    
    // Pagination for large datasets
    @Query("SELECT c FROM Course c WHERE c.title LIKE %:keyword% OR c.description LIKE %:keyword%")
    Page<Course> searchCourses(@Param("keyword") String keyword, Pageable pageable);
    
    // Projection for specific fields
    @Query("SELECT new com.edubook.dto.CourseSummaryDto(c.id, c.title, c.price) FROM Course c")
    List<CourseSummaryDto> findCourseSummaries();
}
```

### Frontend Optimization

#### Code Splitting
```jsx
import { lazy, Suspense } from 'react';

// Lazy load components
const AdminPanel = lazy(() => import('./components/AdminPanel'));
const TestTaking = lazy(() => import('./components/TestTaking'));
const Analytics = lazy(() => import('./components/Analytics'));

const App = () => {
    return (
        <Suspense fallback={<div>Loading...</div>}>
            <Routes>
                <Route path="/admin" element={<AdminPanel />} />
                <Route path="/test/:id" element={<TestTaking />} />
                <Route path="/analytics" element={<Analytics />} />
            </Routes>
        </Suspense>
    );
};
```

#### Memoization and Optimization
```jsx
import { memo, useMemo, useCallback } from 'react';

// Memoized component to prevent unnecessary re-renders
const CourseCard = memo(({ course, onEnroll }) => {
    const formattedPrice = useMemo(() => {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(course.price);
    }, [course.price]);
    
    const handleEnroll = useCallback(() => {
        onEnroll(course.id);
    }, [course.id, onEnroll]);
    
    return (
        <Card>
            <CardContent>
                <Typography variant="h6">{course.title}</Typography>
                <Typography variant="body2">{formattedPrice}</Typography>
                <Button onClick={handleEnroll}>Enroll</Button>
            </CardContent>
        </Card>
    );
});
```

### API Optimization

#### Response Compression
```java
@Configuration
public class CompressionConfig {
    
    @Bean
    public FilterRegistrationBean<GzipFilter> gzipFilter() {
        FilterRegistrationBean<GzipFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new GzipFilter());
        registration.addUrlPatterns("/api/*");
        return registration;
    }
}
```

#### Response Caching
```java
@RestController
public class CourseController {
    
    @GetMapping("/api/courses/{id}")
    @ResponseBody
    public ResponseEntity<CourseDto> getCourse(@PathVariable Long id) {
        CourseDto course = courseService.getCourseById(id);
        
        return ResponseEntity.ok()
            .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
            .eTag(String.valueOf(course.getVersion()))
            .body(course);
    }
}
```

---

This comprehensive system architecture document provides a complete overview of the EduBook platform's technical design, implementation patterns, and architectural decisions. It serves as a reference for developers, architects, and stakeholders involved in the system's development and maintenance.