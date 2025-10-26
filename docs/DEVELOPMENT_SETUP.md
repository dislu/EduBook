# EduBook Development Setup Guide

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Environment Setup](#environment-setup)
3. [Backend Setup](#backend-setup)
4. [Frontend Setup](#frontend-setup)
5. [Database Configuration](#database-configuration)
6. [Development Workflow](#development-workflow)
7. [Testing](#testing)
8. [Debugging](#debugging)
9. [Code Standards](#code-standards)
10. [Contributing](#contributing)

---

## Prerequisites

### Required Software

#### Java Development
- **Java JDK 8 or higher** (OpenJDK or Oracle JDK)
  ```bash
  # Verify installation
  java -version
  javac -version
  ```

- **Apache Maven 3.6+**
  ```bash
  # Verify installation
  mvn -version
  ```

#### Frontend Development
- **Node.js 16.x or higher**
  ```bash
  # Verify installation
  node --version
  npm --version
  ```

#### Development Tools
- **IDE/Editor**: IntelliJ IDEA, Eclipse, or VS Code
- **Git**: Version control system
- **Postman**: API testing (optional)
- **Database Client**: H2 Console, DBeaver, or similar

#### Optional Tools
- **Docker**: For containerization
- **Redis**: For caching (production)
- **MySQL/PostgreSQL**: For production database

---

## Environment Setup

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/edubook.git
cd edubook
```

### 2. Environment Variables

Create a `.env` file in the project root:
```env
# Database Configuration
DB_URL=jdbc:h2:mem:edubook
DB_USERNAME=sa
DB_PASSWORD=

# JWT Configuration
JWT_SECRET=your-very-long-secret-key-here-min-256-bits
JWT_EXPIRATION=86400000

# Email Configuration (Optional)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your-email@gmail.com
SMTP_PASSWORD=your-app-password

# File Storage
UPLOAD_DIR=./uploads
MAX_FILE_SIZE=10MB

# External APIs (Optional)
PAYMENT_API_KEY=your-payment-api-key
ANALYTICS_API_KEY=your-analytics-key

# Development Settings
DEBUG_MODE=true
LOG_LEVEL=DEBUG
```

### 3. Directory Structure
```
edubook/
├── edubook-backend/          # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/edubook/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   └── README.md
├── edubook-frontend/         # React frontend
│   ├── src/
│   │   ├── components/
│   │   ├── contexts/
│   │   ├── api/
│   │   └── assets/
│   ├── package.json
│   └── README.md
├── docs/                     # Documentation
├── scripts/                  # Build and deployment scripts
├── docker/                   # Docker configuration
└── README.md
```

---

## Backend Setup

### 1. Navigate to Backend Directory
```bash
cd edubook-backend
```

### 2. Install Dependencies
```bash
# Clean and install dependencies
mvn clean install

# Skip tests for faster build
mvn clean install -DskipTests
```

### 3. Configuration Files

#### application.properties
```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Database Configuration
spring.datasource.url=jdbc:h2:mem:edubook
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console (Development only)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Security Configuration
jwt.secret=${JWT_SECRET:default-secret-key-change-in-production}
jwt.expiration=${JWT_EXPIRATION:86400000}

# File Upload Configuration
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
file.upload-dir=${UPLOAD_DIR:./uploads}

# Email Configuration
spring.mail.host=${SMTP_HOST:smtp.gmail.com}
spring.mail.port=${SMTP_PORT:587}
spring.mail.username=${SMTP_USERNAME:}
spring.mail.password=${SMTP_PASSWORD:}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Logging Configuration
logging.level.com.edubook=DEBUG
logging.level.org.springframework.security=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
```

#### application-dev.properties (Development)
```properties
# Development specific settings
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.root=INFO
logging.level.com.edubook=DEBUG

# CORS Configuration for development
cors.allowed-origins=http://localhost:3000
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
cors.allowed-headers=*
cors.allow-credentials=true
```

#### application-prod.properties (Production)
```properties
# Production specific settings
spring.jpa.show-sql=false
spring.jpa.hibernate.ddl-auto=validate
logging.level.root=WARN
logging.level.com.edubook=INFO

# Database Configuration (MySQL example)
spring.datasource.url=jdbc:mysql://localhost:3306/edubook?useSSL=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# Security
server.ssl.enabled=true
server.ssl.key-store=${SSL_KEY_STORE}
server.ssl.key-store-password=${SSL_KEY_STORE_PASSWORD}
```

### 4. Run Backend Server
```bash
# Development mode with auto-reload
mvn spring-boot:run

# With specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# With custom port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Package and run JAR
mvn package
java -jar target/edubook-backend-0.0.1-SNAPSHOT.jar
```

### 5. Verify Backend Setup
- Server should start on `http://localhost:8080`
- API documentation: `http://localhost:8080/api/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`
- Health check: `http://localhost:8080/api/actuator/health`

---

## Frontend Setup

### 1. Navigate to Frontend Directory
```bash
cd edubook-frontend
```

### 2. Install Dependencies
```bash
# Install all dependencies
npm install

# Or use yarn
yarn install
```

### 3. Environment Configuration

#### .env (Development)
```env
# API Configuration
REACT_APP_API_BASE_URL=http://localhost:8080/api
REACT_APP_WS_BASE_URL=ws://localhost:8080/ws

# Authentication
REACT_APP_JWT_STORAGE_KEY=edubook_token
REACT_APP_JWT_REFRESH_THRESHOLD=300000

# Feature Flags
REACT_APP_ENABLE_ANALYTICS=true
REACT_APP_ENABLE_PAYMENTS=false
REACT_APP_ENABLE_CHAT=true

# External Services
REACT_APP_GOOGLE_ANALYTICS_ID=GA_MEASUREMENT_ID
REACT_APP_STRIPE_PUBLIC_KEY=pk_test_your_stripe_key

# Development Settings
REACT_APP_DEBUG_MODE=true
REACT_APP_LOG_LEVEL=debug
```

#### .env.production
```env
# Production API Configuration
REACT_APP_API_BASE_URL=https://api.edubook.com
REACT_APP_WS_BASE_URL=wss://api.edubook.com/ws

# Security
REACT_APP_DEBUG_MODE=false
REACT_APP_LOG_LEVEL=error

# External Services
REACT_APP_GOOGLE_ANALYTICS_ID=GA_PRODUCTION_ID
REACT_APP_STRIPE_PUBLIC_KEY=pk_live_your_stripe_key
```

### 4. Package.json Scripts
```json
{
  "scripts": {
    "start": "react-scripts start",
    "build": "react-scripts build",
    "test": "react-scripts test",
    "eject": "react-scripts eject",
    "lint": "eslint src --ext .js,.jsx,.ts,.tsx",
    "lint:fix": "eslint src --ext .js,.jsx,.ts,.tsx --fix",
    "format": "prettier --write src/**/*.{js,jsx,ts,tsx,json,css,md}",
    "analyze": "npm run build && npx bundle-analyzer build/static/js/*.js",
    "serve": "serve -s build -l 3000"
  }
}
```

### 5. Run Frontend Server
```bash
# Development server with hot reload
npm start

# Build for production
npm run build

# Serve production build locally
npm run serve

# Run tests
npm test

# Run tests with coverage
npm test -- --coverage
```

### 6. Verify Frontend Setup
- Application should open at `http://localhost:3000`
- Check console for any errors
- Verify API connection by trying to log in
- Test responsive design on different screen sizes

---

## Database Configuration

### Development Database (H2)

H2 is configured for development with in-memory storage.

**Access H2 Console:**
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:edubook`
- Username: `sa`
- Password: (leave empty)

### Production Database Setup

#### MySQL Configuration
```sql
-- Create database
CREATE DATABASE edubook CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user
CREATE USER 'edubook_user'@'localhost' IDENTIFIED BY 'strong_password_here';
GRANT ALL PRIVILEGES ON edubook.* TO 'edubook_user'@'localhost';
FLUSH PRIVILEGES;
```

#### PostgreSQL Configuration
```sql
-- Create database
CREATE DATABASE edubook;

-- Create user
CREATE USER edubook_user WITH PASSWORD 'strong_password_here';
GRANT ALL PRIVILEGES ON DATABASE edubook TO edubook_user;
```

#### Update application-prod.properties
```properties
# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/edubook
spring.datasource.username=edubook_user
spring.datasource.password=strong_password_here
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/edubook
spring.datasource.username=edubook_user
spring.datasource.password=strong_password_here
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

---

## Development Workflow

### 1. Git Workflow

#### Branching Strategy
```bash
# Main branches
main          # Production-ready code
develop       # Integration branch for features

# Feature branches
feature/user-authentication
feature/course-management
feature/test-system

# Hotfix branches
hotfix/critical-bug-fix

# Release branches
release/v1.0.0
```

#### Typical Workflow
```bash
# Start new feature
git checkout develop
git pull origin develop
git checkout -b feature/new-feature

# Make changes and commit
git add .
git commit -m "Add new feature: description"

# Push feature branch
git push origin feature/new-feature

# Create Pull Request to develop branch
# After review and approval, merge to develop

# For release
git checkout -b release/v1.1.0 develop
# Final testing and bug fixes
git checkout main
git merge release/v1.1.0
git tag -a v1.1.0 -m "Release version 1.1.0"
```

### 2. Code Organization

#### Backend Structure
```
src/main/java/com/edubook/
├── controller/           # REST controllers
│   ├── AuthController.java
│   ├── CourseController.java
│   └── UserController.java
├── service/             # Business logic
│   ├── impl/           # Service implementations
│   └── interfaces/     # Service interfaces
├── repository/          # Data access layer
├── entity/             # JPA entities
├── dto/                # Data transfer objects
├── config/             # Configuration classes
├── security/           # Security configuration
├── exception/          # Custom exceptions
└── util/               # Utility classes
```

#### Frontend Structure
```
src/
├── components/          # React components
│   ├── auth/           # Authentication components
│   ├── common/         # Reusable components
│   ├── layout/         # Layout components
│   └── pages/          # Page components
├── contexts/           # React contexts
├── hooks/              # Custom hooks
├── api/                # API utilities
├── utils/              # Helper functions
├── styles/             # Global styles
└── assets/             # Static assets
```

### 3. API Development

#### Create New Endpoint
1. **Define Entity** (if needed)
2. **Create Repository** with custom queries
3. **Implement Service** with business logic
4. **Create DTO** for data transfer
5. **Build Controller** with REST endpoints
6. **Add Tests** for all layers
7. **Update API Documentation**

#### Example: New Entity Development
```java
// 1. Entity
@Entity
@Table(name = "announcements")
public class Announcement extends BaseEntity {
    // fields, getters, setters
}

// 2. Repository
@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByPublishedTrueOrderByCreatedAtDesc();
}

// 3. Service
@Service
public class AnnouncementService {
    // business logic methods
}

// 4. DTO
public class AnnouncementDto {
    // fields for API responses
}

// 5. Controller
@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {
    // REST endpoints
}
```

### 4. Frontend Component Development

#### Component Structure
```jsx
// Component file: src/components/pages/Announcements.js
import React, { useState, useEffect } from 'react';
import { Container, Typography, Card } from '@mui/material';
import api from '../../api/api';

const Announcements = () => {
  const [announcements, setAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAnnouncements();
  }, []);

  const fetchAnnouncements = async () => {
    try {
      const response = await api.get('/announcements');
      setAnnouncements(response.data);
    } catch (error) {
      console.error('Error fetching announcements:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container maxWidth="lg">
      {/* Component JSX */}
    </Container>
  );
};

export default Announcements;
```

---

## Testing

### Backend Testing

#### Unit Tests
```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    void shouldCreateUser() {
        // Given
        UserDto userDto = new UserDto("John", "john@test.com");
        User user = new User();
        when(userRepository.save(any())).thenReturn(user);
        
        // When
        User result = userService.createUser(userDto);
        
        // Then
        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }
}
```

#### Integration Tests
```java
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class UserControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldCreateUser() {
        // Test complete request/response cycle
    }
}
```

#### Run Backend Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage
mvn test jacoco:report

# Integration tests only
mvn test -Dtest=**/*IntegrationTest
```

### Frontend Testing

#### Unit Tests (Jest + React Testing Library)
```jsx
import { render, screen, fireEvent } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';
import Login from './Login';

const renderLogin = () => {
  return render(
    <BrowserRouter>
      <Login />
    </BrowserRouter>
  );
};

test('should display login form', () => {
  renderLogin();
  
  expect(screen.getByLabelText(/email/i)).toBeInTheDocument();
  expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
  expect(screen.getByRole('button', { name: /login/i })).toBeInTheDocument();
});

test('should submit form with valid data', async () => {
  renderLogin();
  
  fireEvent.change(screen.getByLabelText(/email/i), {
    target: { value: 'test@example.com' }
  });
  
  fireEvent.click(screen.getByRole('button', { name: /login/i }));
  
  // Assert expected behavior
});
```

#### Run Frontend Tests
```bash
# Run all tests
npm test

# Run tests in watch mode
npm test -- --watch

# Run tests with coverage
npm test -- --coverage

# Run specific test file
npm test Login.test.js
```

---

## Debugging

### Backend Debugging

#### IDE Setup (IntelliJ IDEA)
1. Create Remote Debug Configuration
2. Set Host: localhost, Port: 5005
3. Start application with debug flags:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
   ```

#### Logging Configuration
```properties
# Detailed SQL logging
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Security debugging
logging.level.org.springframework.security=DEBUG

# Custom package logging
logging.level.com.edubook=DEBUG
```

#### Common Debug Points
- Authentication filters
- Service method entry/exit
- Database query execution
- Exception handlers
- Configuration loading

### Frontend Debugging

#### Browser DevTools
- Use React Developer Tools extension
- Monitor Network tab for API calls
- Check Console for JavaScript errors
- Use Sources tab for breakpoints

#### Debug Configuration
```javascript
// Enable debug logging
if (process.env.REACT_APP_DEBUG_MODE === 'true') {
  console.log('Debug mode enabled');
  // Additional debug setup
}

// API request/response logging
api.interceptors.request.use(request => {
  console.log('API Request:', request);
  return request;
});

api.interceptors.response.use(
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

---

## Code Standards

### Backend Standards

#### Java Code Style
```java
// Use proper naming conventions
public class UserService {           // PascalCase for classes
    private UserRepository userRepository;  // camelCase for fields
    
    public User createUser(UserDto userDto) {  // camelCase for methods
        // Method implementation
    }
    
    private static final String DEFAULT_ROLE = "STUDENT";  // UPPER_SNAKE_CASE for constants
}
```

#### Documentation
```java
/**
 * Service class for managing user operations.
 * Handles user creation, authentication, and profile management.
 * 
 * @author Developer Name
 * @since 1.0
 */
@Service
public class UserService {
    
    /**
     * Creates a new user with the provided information.
     * 
     * @param userDto the user data transfer object containing user details
     * @return the created user entity
     * @throws UserAlreadyExistsException if user with email already exists
     */
    public User createUser(UserDto userDto) {
        // Implementation
    }
}
```

#### Exception Handling
```java
// Custom exceptions
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}

// Global exception handler
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        ErrorResponse error = new ErrorResponse("VALIDATION_ERROR", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
```

### Frontend Standards

#### Component Structure
```jsx
// Import order: React, third-party, local
import React, { useState, useEffect } from 'react';
import { Container, Typography, Button } from '@mui/material';
import { useAuth } from '../../contexts/AuthContext';
import api from '../../api/api';

// Props type definition
interface ComponentProps {
  title: string;
  onSubmit: (data: any) => void;
}

// Component with proper naming and structure
const ComponentName: React.FC<ComponentProps> = ({ title, onSubmit }) => {
  // State declarations
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  
  // Custom hooks
  const { user } = useAuth();
  
  // Effects
  useEffect(() => {
    // Effect logic
  }, []);
  
  // Event handlers
  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    // Handler logic
  };
  
  // Render methods (if complex)
  const renderContent = () => {
    // Render logic
  };
  
  // Main render
  return (
    <Container>
      {/* JSX content */}
    </Container>
  );
};

export default ComponentName;
```

#### CSS/Styling Standards
```jsx
// Use Material-UI's sx prop for styling
<Box
  sx={{
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    padding: 2,
    margin: 'auto',
    maxWidth: 600,
    backgroundColor: 'background.paper',
    borderRadius: 1,
    boxShadow: 1,
  }}
>
  {/* Content */}
</Box>

// For complex styles, use styled components
const StyledContainer = styled(Container)(({ theme }) => ({
  marginTop: theme.spacing(4),
  marginBottom: theme.spacing(4),
  [theme.breakpoints.down('sm')]: {
    padding: theme.spacing(1),
  },
}));
```

### General Guidelines

#### Git Commit Messages
```
feat: add user authentication system
fix: resolve course enrollment bug
docs: update API documentation
style: format code according to standards
refactor: improve database query performance
test: add unit tests for user service
chore: update dependencies
```

#### Code Review Checklist
- [ ] Code follows established conventions
- [ ] All tests pass
- [ ] Documentation is updated
- [ ] No security vulnerabilities
- [ ] Performance considerations addressed
- [ ] Backwards compatibility maintained
- [ ] Error handling is appropriate

---

## Contributing

### 1. Setting Up Development Environment
1. Fork the repository
2. Clone your fork locally
3. Set up upstream remote
4. Follow setup instructions above

### 2. Making Changes
1. Create feature branch from develop
2. Make changes following code standards
3. Add/update tests as needed
4. Update documentation
5. Test thoroughly

### 3. Submitting Changes
1. Push feature branch to your fork
2. Create Pull Request to develop branch
3. Fill out PR template completely
4. Address review feedback
5. Merge after approval

### 4. Pull Request Template
```markdown
## Description
Brief description of changes made.

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests pass
- [ ] Integration tests pass
- [ ] Manual testing completed

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] No merge conflicts
```

---

This development setup guide provides comprehensive instructions for setting up and working with the EduBook platform. For additional help, refer to the API documentation or contact the development team.