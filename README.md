# EduBook - React.js + Spring Boot Application

## Project Structure

This project has been converted from a traditional HTML/CSS/JavaScript website to a modern full-stack application:

```
text-book/
├── edubook-react/          # React.js Frontend
│   ├── public/
│   ├── src/
│   │   ├── components/     # React components
│   │   │   ├── Layout/     # Header, Footer, Navigation
│   │   │   └── Auth/       # Login, Register components
│   │   ├── pages/          # Page components (Home, Courses, TestSeries)
│   │   ├── services/       # API service layer
│   │   ├── hooks/          # Custom React hooks
│   │   ├── styles/         # Styled-components theme and globals
│   │   └── assets/         # Images, logos, etc.
│   └── package.json
├── edubook-backend/        # Spring Boot Backend
│   ├── src/main/java/com/edubook/
│   │   ├── controller/     # REST API endpoints
│   │   ├── entity/         # JPA entities
│   │   ├── repository/     # Data access layer
│   │   ├── service/        # Business logic
│   │   ├── security/       # JWT and security configuration
│   │   ├── dto/            # Data transfer objects
│   │   └── config/         # Application configuration
│   └── pom.xml
└── README.md
```

## Technologies Used

### Frontend (React.js)
- **React 18** - Component-based UI library
- **React Router DOM** - Client-side routing
- **Styled Components** - CSS-in-JS styling
- **React Query** - Server state management
- **Framer Motion** - Animations and transitions
- **React Hook Form** - Form handling and validation
- **Axios** - HTTP client
- **React Hot Toast** - Toast notifications

### Backend (Spring Boot)
- **Spring Boot 3.2** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **JWT** - Token-based authentication
- **H2 Database** - In-memory database (development)
- **PostgreSQL** - Production database support
- **SpringDoc OpenAPI** - API documentation
- **ModelMapper** - Object mapping

## Features Implemented

### 🔐 Authentication System
- User registration and login
- JWT-based authentication
- Role-based access control (Student, Instructor, Admin)
- Password validation and security

### 📚 Course Management
- Browse courses by category
- Course enrollment system
- Instructor profiles
- Course ratings and reviews
- Progress tracking

### 📝 Test Series System
- Multiple choice questions
- Timed tests
- Category-wise test organization
- Result tracking and analytics
- Test history

### 🎯 User Features
- User profiles and management
- Enrollment tracking
- Performance analytics
- Certificate generation

## Database Schema

### Core Entities
1. **User** - User accounts and profiles
2. **Role** - User roles and permissions
3. **Course** - Educational courses
4. **Lesson** - Individual course lessons
5. **CourseEnrollment** - User course enrollments
6. **TestSeries** - Collections of tests
7. **Test** - Individual tests
8. **Question** - Test questions
9. **QuestionOption** - Multiple choice options

## API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout
- `GET /api/auth/verify` - Token verification

### Courses
- `GET /api/courses` - Get all courses
- `GET /api/courses/{id}` - Get course by ID
- `GET /api/courses/category/{category}` - Get courses by category
- `POST /api/courses/{id}/enroll` - Enroll in course

### Test Series
- `GET /api/test-series` - Get all test series
- `GET /api/test-series/{id}` - Get test series by ID
- `POST /api/test-series/{id}/start` - Start test
- `POST /api/test-series/{id}/submit` - Submit test

### User Management
- `GET /api/user/profile` - Get user profile
- `PUT /api/user/profile` - Update user profile
- `GET /api/user/enrollments` - Get user enrollments
- `GET /api/user/test-history` - Get test history

## Setup Instructions

### Prerequisites
- Node.js 16+ and npm
- Java 17+
- Maven 3.6+
- Git

### Frontend Setup (React.js)

1. **Navigate to React directory:**
   ```bash
   cd edubook-react
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start development server:**
   ```bash
   npm start
   ```
   The React app will run on `http://localhost:3000`

### Backend Setup (Spring Boot)

1. **Navigate to backend directory:**
   ```bash
   cd edubook-backend
   ```

2. **Install dependencies and run:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
   The Spring Boot API will run on `http://localhost:8080`

3. **Database Console (H2):**
   - URL: `http://localhost:8080/api/h2-console`
   - JDBC URL: `jdbc:h2:mem:edubook`
   - Username: `sa`
   - Password: (leave empty)

### API Documentation
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/api-docs`

## Environment Configuration

### Frontend (.env)
```
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_ENV=development
```

### Backend (application.properties)
```
# Database Configuration
spring.datasource.url=jdbc:h2:mem:edubook
spring.datasource.username=sa
spring.datasource.password=

# JWT Configuration
edubook.jwt.secret=mySecretKey
edubook.jwt.expiration=86400000

# CORS Configuration
edubook.cors.allowed-origins=http://localhost:3000
```

## Development Workflow

### Adding New Features

1. **Backend (API First):**
   - Create entity in `entity/` package
   - Add repository in `repository/` package
   - Implement service in `service/` package
   - Create controller in `controller/` package
   - Add DTOs in `dto/` package

2. **Frontend (Component Based):**
   - Create component in `components/` or `pages/`
   - Add API service in `services/api.js`
   - Implement UI with styled-components
   - Add routing if needed
   - Connect with React Query for data fetching

### Testing

#### Backend Tests
```bash
cd edubook-backend
mvn test
```

#### Frontend Tests
```bash
cd edubook-react
npm test
```

## Deployment

### Production Build

#### Frontend
```bash
cd edubook-react
npm run build
```

#### Backend
```bash
cd edubook-backend
mvn clean package
java -jar target/edubook-backend-0.0.1-SNAPSHOT.jar
```

### Docker Deployment
```bash
# Backend Dockerfile
FROM openjdk:17-jdk-alpine
COPY target/edubook-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]

# Frontend Dockerfile
FROM node:16-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
EXPOSE 80
```

## Key Differences from Original

### Architecture Changes
1. **Static to Dynamic:** Converted from static HTML to dynamic React components
2. **Client-Server:** Split into separate frontend and backend applications
3. **State Management:** Added proper state management with React Query
4. **Authentication:** Implemented JWT-based authentication system
5. **Database:** Added persistent data storage with JPA entities

### Enhanced Features
1. **Real Authentication:** Actual user registration and login
2. **Data Persistence:** Courses, tests, and user data stored in database
3. **API-Driven:** All data fetched through REST APIs
4. **Responsive Design:** Modern responsive design with styled-components
5. **Performance:** Optimized with React Query caching and lazy loading

### Scalability Improvements
1. **Microservices Ready:** Clean separation of concerns
2. **Database Flexibility:** Support for H2, PostgreSQL, MySQL
3. **Caching:** Built-in caching with React Query
4. **Security:** JWT tokens, password encryption, CORS protection
5. **Documentation:** Auto-generated API documentation

## Troubleshooting

### Common Issues

1. **CORS Errors:**
   - Ensure backend CORS configuration includes frontend URL
   - Check `edubook.cors.allowed-origins` in application.properties

2. **Database Connection:**
   - Verify H2 console access
   - Check database URL and credentials

3. **Authentication Issues:**
   - Verify JWT secret configuration
   - Check token expiration settings

4. **Build Errors:**
   - Clear npm cache: `npm cache clean --force`
   - Clear Maven cache: `mvn clean`

### Support
For issues and questions, check:
1. Console logs (both frontend and backend)
2. Network tab for API call failures
3. Database console for data verification
4. Swagger UI for API testing

## Future Enhancements

1. **Real-time Features:** WebSocket integration for live classes
2. **File Upload:** Course materials and user avatars
3. **Payment Integration:** Course payment processing
4. **Mobile App:** React Native mobile application
5. **Analytics:** Detailed learning analytics dashboard
6. **Notifications:** Email and push notifications
7. **Social Features:** Student forums and discussions# EduBook
