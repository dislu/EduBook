# EduBook - Educational Platform

## 📋 Project Description

**EduBook** is a comprehensive web-based learning management system built with modern technologies. It provides a complete educational ecosystem featuring user authentication, course management, interactive testing, and progress tracking for both students and instructors.

### 🎯 Key Features
- **User Management** - Secure registration/login with JWT authentication
- **Course Catalog** - Browse and enroll in categorized courses  
- **Interactive Testing** - Take quizzes with multiple choice questions
- **Progress Tracking** - Monitor learning achievements and scores
- **Admin Dashboard** - Manage users, courses, and system content
- **Responsive Design** - Modern UI with Material-UI components

## 🏗️ Project Structure

```
EduBook/
├── backend/                # Spring Boot API Server
│   ├── src/main/java/com/edubook/
│   │   ├── controller/     # REST API endpoints
│   │   ├── entity/         # JPA entities (User, Course, Test, etc.)
│   │   ├── repository/     # Data access layer
│   │   ├── service/        # Business logic
│   │   ├── security/       # JWT authentication & authorization
│   │   ├── dto/            # Data transfer objects
│   │   └── config/         # Application configuration
│   └── pom.xml            # Maven dependencies
├── frontend/               # React Frontend Application (Material-UI)
│   ├── public/             # Static assets
│   ├── src/
│   │   ├── components/     # Reusable React components
│   │   │   ├── auth/       # Login, Register components
│   │   │   ├── common/     # Shared components (ProtectedRoute, etc.)
│   │   │   ├── layout/     # Header, Footer, Layout
│   │   │   └── pages/      # Page components (Dashboard, Courses, Tests)
│   │   ├── contexts/       # React Context providers
│   │   └── services/       # API integration layer
│   └── package.json       # npm dependencies
├── docs/                   # Project documentation
└── setup scripts/          # Quick start batch files
```

## 🛠️ Technology Stack

### Backend (Spring Boot 2.7.18)
- **Java 8** - Programming language
- **Spring Boot** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence layer
- **H2 Database** - In-memory database for development
- **SpringDoc OpenAPI** - API documentation and Swagger UI
- **ModelMapper** - Object mapping utility
- **Maven** - Build automation and dependency management

### Frontend (React 18+)
- **React** - Component-based UI library
- **React Router DOM** - Client-side routing and navigation
- **Material-UI (@mui/material)** - Modern React UI components
- **Axios** - HTTP client for API calls
- **Styled Components** - CSS-in-JS styling solution
- **React Hook Form** - Form handling and validation
- **Framer Motion** - Smooth animations and transitions

## 🚀 Quick Start

### Prerequisites
- **Java 8+** and **Maven 3.6+**
- **Node.js 16+** and **npm**
- **Git** for version control

### Option 1: Use Automated Scripts (Windows)
```batch
# Start both backend and frontend automatically
.\start-application.bat

# Or start them separately
.\start-backend.bat
.\start-frontend.bat
```

### Option 2: Manual Setup

#### Backend Setup
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
Backend will start on: `http://localhost:8080/api`

#### Frontend Setup  
```bash
cd frontend
npm install
npm start
```
Frontend will start on: `http://localhost:3000`

## 🎯 Application Features

### Core Functionality
- **User Authentication** - JWT-based login/register system
- **Course Management** - Browse, enroll, and track course progress
- **Interactive Testing** - Multiple-choice quizzes with scoring
- **User Dashboard** - Personal progress and enrollment tracking
- **Admin Panel** - Manage users, courses, and test content

### Database Entities
- **User** - User accounts with role-based access
- **Course** - Educational content with categories
- **Test** - Quizzes with questions and scoring
- **Enrollment** - User-course relationship tracking

## 🔧 Development Information

### API Endpoints
- **Authentication:** `/api/auth/login`, `/api/auth/register`
- **Courses:** `/api/courses`, `/api/courses/{id}/enroll`
- **Tests:** `/api/tests`, `/api/tests/{id}/submit`
- **Users:** `/api/user/profile`, `/api/user/enrollments`

### Development Tools
- **H2 Database Console:** `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:edubook`
  - Username: `sa` | Password: (empty)
- **API Documentation:** `http://localhost:8080/swagger-ui.html`

### Default Ports
- **Backend API:** `http://localhost:8080/api`
- **Frontend App:** `http://localhost:3000`

## 📁 Project Documentation

Comprehensive documentation is available in the [`docs/`](docs/) directory:
- **[Architecture Guide](docs/ARCHITECTURE_GUIDE.md)** - System design and structure
- **[Database Design](docs/DATABASE_DESIGN.md)** - Schema and relationships  
- **[Security Guide](docs/SECURITY_GUIDE.md)** - Authentication and authorization
- **[API Documentation](docs/API_DOCUMENTATION.md)** - Complete endpoint reference
- **[Testing Guide](docs/TESTING_GUIDE.md)** - Test coverage and procedures
- **[Deployment Guide](docs/DEPLOYMENT_GUIDE.md)** - Production deployment
- **[Troubleshooting Guide](docs/TROUBLESHOOTING_GUIDE.md)** - Common issues
- **[Log Checking Guide](docs/LOG_CHECKING_GUIDE.md)** - Monitoring and logs

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For questions and support, please open an issue in the GitHub repository.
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
