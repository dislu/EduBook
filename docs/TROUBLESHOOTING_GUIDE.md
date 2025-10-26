# EduBook Troubleshooting Guide

## Table of Contents
1. [Common Issues Overview](#common-issues-overview)
2. [Application Startup Issues](#application-startup-issues)
3. [Database Connection Problems](#database-connection-problems)
4. [Authentication & Authorization Issues](#authentication--authorization-issues)
5. [Frontend Build & Runtime Issues](#frontend-build--runtime-issues)
6. [API & Network Problems](#api--network-problems)
7. [Performance Issues](#performance-issues)
8. [File Upload Problems](#file-upload-problems)
9. [Testing Issues](#testing-issues)
10. [Production Deployment Issues](#production-deployment-issues)
11. [Logging & Debugging](#logging--debugging)
12. [Maintenance Procedures](#maintenance-procedures)

---

## Common Issues Overview

This guide provides step-by-step solutions for common issues encountered in the EduBook platform. Issues are categorized by component and include symptoms, root causes, and resolution steps.

### Quick Diagnostic Checklist

Before diving into specific troubleshooting:

1. **Check System Status**
   - Is the backend application running? (Port 8080)
   - Is the frontend application running? (Port 3000)
   - Is the database accessible?
   - Are there any error messages in console logs?

2. **Verify Environment**
   - Java version compatibility (Java 11+)
   - Node.js version compatibility (Node 16+)
   - Database version and connectivity
   - Environment variables set correctly

3. **Check Recent Changes**
   - Recent code commits
   - Configuration changes
   - Dependency updates
   - Infrastructure modifications

---

## Application Startup Issues

### Backend Won't Start

#### Symptom: Spring Boot Application Fails to Start
```bash
Error: Could not find or load main class com.edubook.EduBookApplication
```

**Root Cause**: Classpath or build issues

**Solution**:
```bash
# Clean and rebuild
mvn clean compile
mvn clean install

# Check if main class exists
find . -name "EduBookApplication.java"

# Verify pom.xml has correct main class configuration
```

#### Symptom: Port Already in Use
```bash
Error starting ApplicationContext. Port 8080 was already in use.
```

**Root Cause**: Another process is using port 8080

**Solution**:
```bash
# Find process using port 8080
netstat -ano | findstr :8080
# Windows: taskkill /PID <PID> /F
# Linux: kill -9 <PID>

# Or change port in application.properties
server.port=8081
```

#### Symptom: Bean Creation Failures
```bash
Error creating bean with name 'dataSource': Bean instantiation via factory method failed
```

**Root Cause**: Database configuration issues

**Solution**:
1. Check database connection properties
```properties
# application.properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
```

2. Verify database driver dependency in pom.xml
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Frontend Won't Start

#### Symptom: React Development Server Fails
```bash
Error: Cannot find module 'react-scripts'
```

**Root Cause**: Missing dependencies

**Solution**:
```bash
# Navigate to frontend directory
cd edubook-frontend

# Clear npm cache and reinstall
npm cache clean --force
rm -rf node_modules package-lock.json
npm install

# Start development server
npm start
```

#### Symptom: Node Version Compatibility Issues
```bash
Error: Node version not supported
```

**Root Cause**: Incompatible Node.js version

**Solution**:
```bash
# Check Node version
node --version

# Install compatible version (Node 16+)
# Using nvm (Node Version Manager)
nvm install 18.17.0
nvm use 18.17.0

# Verify and restart
npm start
```

---

## Database Connection Problems

### H2 Database Issues

#### Symptom: H2 Console Not Accessible
```bash
Whitelabel Error Page: This application has no explicit mapping for /error
```

**Root Cause**: H2 console not enabled or path issues

**Solution**:
1. Enable H2 console in application.properties
```properties
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

2. Access H2 console at: `http://localhost:8080/h2-console`
3. Use connection details:
   - JDBC URL: `jdbc:h2:mem:testdb`
   - Username: `sa`
   - Password: (leave empty)

#### Symptom: Table Not Found Errors
```bash
Table "USERS" not found; SQL statement: SELECT * FROM users
```

**Root Cause**: Schema not created or wrong database configuration

**Solution**:
1. Check JPA configuration
```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

2. Verify entity annotations
```java
@Entity
@Table(name = "users")
public class User {
    // Entity definition
}
```

3. Check for data.sql initialization script

### MySQL Production Database Issues

#### Symptom: Access Denied for User
```bash
Access denied for user 'edubook'@'localhost' (using password: YES)
```

**Root Cause**: Incorrect credentials or user permissions

**Solution**:
1. Verify credentials in application-production.properties
```properties
spring.datasource.username=${DB_USERNAME:edubook}
spring.datasource.password=${DB_PASSWORD:password}
```

2. Create/verify database user
```sql
CREATE USER 'edubook'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON edubook.* TO 'edubook'@'localhost';
FLUSH PRIVILEGES;
```

#### Symptom: Database Connection Pool Issues
```bash
HikariPool-1 - Connection is not available, request timed out after 30000ms
```

**Root Cause**: Connection pool exhaustion

**Solution**:
1. Adjust connection pool settings
```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.idle-timeout=300000
```

2. Check for connection leaks in code
3. Monitor active connections

---

## Authentication & Authorization Issues

### JWT Token Problems

#### Symptom: Invalid JWT Token
```bash
JWT token is expired or invalid
```

**Root Cause**: Token expiration or signature issues

**Solution**:
1. Check token expiration settings
```java
private int jwtExpiration = 86400000; // 24 hours
```

2. Verify JWT secret key consistency
```properties
jwt.secret=${JWT_SECRET:edubook_secret_key_2023}
```

3. Clear browser storage and re-login
```javascript
localStorage.removeItem('token');
localStorage.removeItem('user');
```

#### Symptom: Access Denied (403 Forbidden)
```bash
Access Denied: User does not have required role
```

**Root Cause**: Insufficient user permissions

**Solution**:
1. Check user role in database
```sql
SELECT username, role FROM users WHERE username = 'your_username';
```

2. Verify security configuration
```java
@PreAuthorize("hasRole('INSTRUCTOR') or hasRole('ADMIN')")
public Course createCourse(Course course) {
    // Method implementation
}
```

3. Update user role if necessary
```sql
UPDATE users SET role = 'INSTRUCTOR' WHERE username = 'your_username';
```

### Login Issues

#### Symptom: Login Always Fails with Valid Credentials
```bash
Bad credentials
```

**Root Cause**: Password encoding mismatch

**Solution**:
1. Check password encoder configuration
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

2. Verify password storage format in database
3. Reset password if needed
```java
String encodedPassword = passwordEncoder.encode("newPassword");
```

---

## Frontend Build & Runtime Issues

### React Build Problems

#### Symptom: Build Fails with Memory Issues
```bash
JavaScript heap out of memory
```

**Root Cause**: Insufficient memory for build process

**Solution**:
1. Increase Node memory
```bash
# Windows
set NODE_OPTIONS=--max_old_space_size=4096
npm run build

# Linux/Mac
NODE_OPTIONS=--max_old_space_size=4096 npm run build
```

2. Or add to package.json
```json
{
  "scripts": {
    "build": "NODE_OPTIONS=--max_old_space_size=4096 react-scripts build"
  }
}
```

#### Symptom: Module Not Found Errors
```bash
Module not found: Can't resolve 'axios' in '/src/services'
```

**Root Cause**: Missing dependency

**Solution**:
```bash
# Install missing dependency
npm install axios

# Or install all dependencies
npm install
```

### React Runtime Issues

#### Symptom: White Screen (Blank Page)
**Root Cause**: JavaScript errors preventing render

**Solution**:
1. Check browser console for errors
2. Check React DevTools
3. Add error boundaries
```javascript
class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true };
  }

  componentDidCatch(error, errorInfo) {
    console.error('Error caught by boundary:', error, errorInfo);
  }

  render() {
    if (this.state.hasError) {
      return <h1>Something went wrong.</h1>;
    }
    return this.props.children;
  }
}
```

#### Symptom: API Calls Failing (CORS Issues)
```bash
Cross-Origin Request Blocked
```

**Root Cause**: CORS configuration issues

**Solution**:
1. Configure CORS in backend
```java
@CrossOrigin(origins = "http://localhost:3000")
@RestController
public class CourseController {
    // Controller methods
}
```

2. Or global CORS configuration
```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
```

---

## API & Network Problems

### API Response Issues

#### Symptom: 500 Internal Server Error
```bash
HTTP 500 - Internal Server Error
```

**Root Cause**: Unhandled exceptions in backend

**Solution**:
1. Check application logs
```bash
tail -f logs/application.log
```

2. Add global exception handler
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        logger.error("Unexpected error occurred", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal server error"));
    }
}
```

#### Symptom: Slow API Responses
```bash
API calls taking > 5 seconds
```

**Root Cause**: Performance bottlenecks

**Solution**:
1. Enable SQL logging to identify slow queries
```properties
spring.jpa.show-sql=true
logging.level.org.hibernate.SQL=DEBUG
```

2. Add database indexes for frequently queried columns
```sql
CREATE INDEX idx_course_category_active ON courses(category_id, active);
CREATE INDEX idx_user_email ON users(email);
```

3. Implement caching
```java
@Cacheable("courses")
public List<Course> getAllCourses() {
    return courseRepository.findAll();
}
```

### Network Connectivity Issues

#### Symptom: Cannot Connect to Backend from Frontend
```bash
Network Error: ERR_CONNECTION_REFUSED
```

**Root Cause**: Backend not running or wrong URL

**Solution**:
1. Verify backend is running
```bash
curl http://localhost:8080/api/health
```

2. Check API base URL in frontend
```javascript
// src/config/api.js
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';
```

3. Verify environment variables
```bash
# .env file in frontend
REACT_APP_API_URL=http://localhost:8080/api
```

---

## Performance Issues

### Backend Performance Problems

#### Symptom: High CPU Usage
**Root Cause**: Inefficient queries or algorithms

**Solution**:
1. Profile with JProfiler or similar tools
2. Optimize database queries
```java
// Use pagination for large datasets
@Query("SELECT c FROM Course c WHERE c.active = true")
Page<Course> findActiveCourses(Pageable pageable);

// Use fetch joins to avoid N+1 queries
@Query("SELECT c FROM Course c JOIN FETCH c.instructor WHERE c.id = :id")
Optional<Course> findByIdWithInstructor(@Param("id") Long id);
```

3. Implement async processing
```java
@Async
public CompletableFuture<Void> sendNotificationAsync(String message) {
    // Async notification logic
    return CompletableFuture.completedFuture(null);
}
```

#### Symptom: Memory Leaks
**Root Cause**: Objects not being garbage collected

**Solution**:
1. Monitor heap usage
```bash
jstat -gc -t <pid> 5s
```

2. Use memory profiler to identify leaks
3. Review code for static collections or listeners not being cleaned up

### Frontend Performance Problems

#### Symptom: Slow Page Loading
**Root Cause**: Large bundle size or inefficient rendering

**Solution**:
1. Analyze bundle size
```bash
npm install -g webpack-bundle-analyzer
npx webpack-bundle-analyzer build/static/js/*.js
```

2. Implement code splitting
```javascript
const LazyComponent = React.lazy(() => import('./LazyComponent'));

function App() {
  return (
    <Suspense fallback={<div>Loading...</div>}>
      <LazyComponent />
    </Suspense>
  );
}
```

3. Optimize React rendering
```javascript
// Use React.memo for expensive components
const ExpensiveComponent = React.memo(({ data }) => {
  return <div>{/* Expensive rendering */}</div>;
});

// Use useMemo for expensive calculations
const expensiveValue = useMemo(() => {
  return heavyCalculation(data);
}, [data]);
```

---

## File Upload Problems

### Upload Failures

#### Symptom: File Upload Returns 413 Error
```bash
413 Payload Too Large
```

**Root Cause**: File size exceeds server limits

**Solution**:
1. Increase file size limits
```properties
# application.properties
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

2. Configure web server limits (if using nginx)
```nginx
client_max_body_size 10M;
```

#### Symptom: Unsupported File Type Error
```bash
File type not supported
```

**Root Cause**: File type validation restrictions

**Solution**:
1. Check allowed file types in backend
```java
private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
    "image/jpeg", "image/png", "application/pdf"
);
```

2. Update validation if needed
3. Check file extension validation

---

## Testing Issues

### Unit Test Failures

#### Symptom: Tests Fail Due to Database State
```bash
javax.persistence.EntityNotFoundException: User not found
```

**Root Cause**: Test data dependencies or transaction issues

**Solution**:
1. Use @Transactional on test methods
```java
@Test
@Transactional
@Rollback
void testUserCreation() {
    // Test logic
}
```

2. Create test data in @BeforeEach methods
```java
@BeforeEach
void setUp() {
    User testUser = User.builder()
            .username("test")
            .email("test@example.com")
            .build();
    userRepository.save(testUser);
}
```

### Integration Test Issues

#### Symptom: Tests Pass Individually But Fail in Suite
**Root Cause**: Test interdependencies or shared state

**Solution**:
1. Ensure test isolation
2. Use @DirtiesContext when needed
```java
@Test
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
void testThatChangesApplicationContext() {
    // Test logic
}
```

3. Use @TestPropertySource for test-specific configuration
```java
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
```

---

## Production Deployment Issues

### Docker Deployment Problems

#### Symptom: Container Exits Immediately
```bash
Container exited with code 1
```

**Root Cause**: Application startup failure in container

**Solution**:
1. Check container logs
```bash
docker logs container_name
```

2. Verify Dockerfile configuration
```dockerfile
FROM openjdk:11-jre-slim
COPY target/edubook-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
EXPOSE 8080
```

3. Check environment variables
```bash
docker run -e SPRING_PROFILES_ACTIVE=production app_image
```

### Database Migration Issues

#### Symptom: Migration Fails on Production
```bash
Flyway migration failed
```

**Root Cause**: Schema conflicts or data inconsistencies

**Solution**:
1. Backup database before migration
```bash
mysqldump -u username -p database_name > backup.sql
```

2. Check migration scripts
```sql
-- V1__Create_tables.sql
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- table definition
);
```

3. Use manual migration if automated fails
```bash
# Connect to database and run migration manually
mysql -u username -p database_name < migration.sql
```

---

## Logging & Debugging

### Enable Debug Logging

#### Backend Debug Configuration
```properties
# application-debug.properties
logging.level.com.edubook=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Log to file
logging.file.name=logs/edubook-debug.log
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

#### Frontend Debug Configuration
```javascript
// Enable React DevTools
if (process.env.NODE_ENV === 'development') {
  console.log('Development mode - React DevTools enabled');
}

// Add axios request/response interceptors
axios.interceptors.request.use(request => {
  console.log('API Request:', request);
  return request;
});

axios.interceptors.response.use(
  response => {
    console.log('API Response:', response);
    return response;
  },
  error => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);
```

### Log Analysis Tools

#### Useful Log Patterns
```bash
# Find authentication errors
grep "Authentication" logs/application.log

# Find database errors
grep -i "SQLException\|JDBCException" logs/application.log

# Find memory issues
grep -i "OutOfMemoryError\|heap" logs/application.log

# Monitor API response times
grep "Completed.*in.*ms" logs/application.log | awk '{print $NF}' | sort -n
```

#### Log Monitoring Setup
```bash
# Real-time log monitoring
tail -f logs/application.log | grep ERROR

# Log rotation setup (logback-spring.xml)
<rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
    <fileNamePattern>logs/archived/application.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
    <maxFileSize>50MB</maxFileSize>
    <maxHistory>30</maxHistory>
    <totalSizeCap>1GB</totalSizeCap>
</rollingPolicy>
```

---

## Maintenance Procedures

### Regular Maintenance Tasks

#### Database Maintenance
```sql
-- Optimize tables (MySQL)
OPTIMIZE TABLE courses, users, enrollments;

-- Update table statistics
ANALYZE TABLE courses, users, enrollments;

-- Check for orphaned records
SELECT * FROM enrollments e 
LEFT JOIN users u ON e.user_id = u.id 
WHERE u.id IS NULL;
```

#### Application Cache Cleanup
```java
@Scheduled(fixedRate = 3600000) // Every hour
public void cleanupExpiredSessions() {
    // Remove expired JWT tokens from blacklist
    redisTemplate.delete("expired_sessions:*");
}
```

#### Log Cleanup
```bash
#!/bin/bash
# cleanup-logs.sh
find /var/log/edubook -name "*.log" -mtime +30 -delete
find /var/log/edubook -name "*.gz" -mtime +90 -delete
```

### Health Check Endpoints

#### Backend Health Check
```java
@RestController
public class HealthController {
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/health/detailed")
    public ResponseEntity<Map<String, Object>> detailedHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("application", "UP");
        health.put("database", checkDatabaseHealth());
        health.put("memory", getMemoryInfo());
        return ResponseEntity.ok(health);
    }
}
```

#### Monitoring Script
```bash
#!/bin/bash
# monitor.sh
echo "EduBook Health Check - $(date)"
echo "=============================="

# Check backend
backend_status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/health)
echo "Backend Status: $backend_status"

# Check frontend
frontend_status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:3000)
echo "Frontend Status: $frontend_status"

# Check database
mysql_status=$(systemctl is-active mysql)
echo "MySQL Status: $mysql_status"

# Check disk space
disk_usage=$(df -h / | awk 'NR==2 {print $5}')
echo "Disk Usage: $disk_usage"

# Check memory usage
memory_usage=$(free -m | awk 'NR==2{printf "%.2f%%", $3*100/$2 }')
echo "Memory Usage: $memory_usage"
```

---

This troubleshooting guide provides comprehensive solutions for common issues in the EduBook platform. For issues not covered here, check application logs, enable debug logging, and consider reaching out to the development team with specific error messages and steps to reproduce the problem.