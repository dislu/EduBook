# EduBook API Reference

## Overview
This document provides comprehensive documentation for all EduBook platform REST API endpoints.

**Base URL**: `http://localhost:8080/api`  
**Authentication**: JWT Bearer Token  
**Content-Type**: `application/json`

## Table of Contents
1. [Authentication](#authentication)
2. [Users](#users)
3. [Courses](#courses)
4. [Categories](#categories)
5. [Tests](#tests)
6. [Enrollments](#enrollments)
7. [Analytics](#analytics)
8. [Notifications](#notifications)
9. [Error Responses](#error-responses)

---

## Authentication

### Register User
```http
POST /auth/register
```

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "role": "STUDENT"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "STUDENT"
  }
}
```

### Login User
```http
POST /auth/login
```

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "role": "STUDENT"
  }
}
```

### Refresh Token
```http
POST /auth/refresh
Authorization: Bearer {token}
```

---

## Users

### Get User Profile
```http
GET /users/profile
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "STUDENT",
  "phoneNumber": "+1234567890",
  "bio": "Computer Science student",
  "profileImageUrl": "https://example.com/avatar.jpg",
  "totalCoursesEnrolled": 5,
  "totalTestsTaken": 12,
  "averageScore": 85.5,
  "createdAt": "2024-01-15T10:00:00Z"
}
```

### Update User Profile
```http
PUT /users/profile
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "name": "John Smith",
  "phoneNumber": "+1234567890",
  "bio": "Updated bio",
  "profileImageUrl": "https://example.com/new-avatar.jpg"
}
```

### Change Password
```http
POST /users/change-password
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "currentPassword": "oldpassword123",
  "newPassword": "newpassword456"
}
```

### Get User Statistics
```http
GET /users/statistics
Authorization: Bearer {token}
```

**Response:**
```json
{
  "totalCourses": 5,
  "completedCourses": 3,
  "totalTests": 12,
  "averageScore": 85.5,
  "totalStudyTime": 240,
  "achievements": ["First Course", "Test Master", "High Achiever"]
}
```

---

## Courses

### Get All Courses (Public)
```http
GET /courses?page=0&size=10&search=javascript&category=1
```

**Query Parameters:**
- `page`: Page number (default: 0)
- `size`: Page size (default: 10)
- `search`: Search keyword
- `category`: Category ID filter

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "JavaScript Fundamentals",
      "description": "Learn JavaScript from basics to advanced",
      "shortDescription": "Master JavaScript programming",
      "instructor": {
        "id": 2,
        "name": "Jane Smith",
        "email": "jane@example.com"
      },
      "category": {
        "id": 1,
        "name": "Programming",
        "description": "Programming languages and concepts"
      },
      "level": "BEGINNER",
      "duration": 40,
      "price": 99.99,
      "enrollmentCount": 150,
      "ratingAverage": 4.5,
      "ratingCount": 45,
      "imageUrl": "https://example.com/course-image.jpg",
      "published": true,
      "createdAt": "2024-01-01T10:00:00Z"
    }
  ],
  "totalElements": 25,
  "totalPages": 3,
  "number": 0,
  "size": 10
}
```

### Get Course Details
```http
GET /courses/{courseId}
```

### Create Course (Instructor/Admin)
```http
POST /courses
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "title": "React Development",
  "description": "Build modern web applications with React",
  "shortDescription": "Learn React.js framework",
  "categoryId": 1,
  "level": "INTERMEDIATE",
  "duration": 60,
  "price": 149.99,
  "imageUrl": "https://example.com/react-course.jpg"
}
```

### Update Course (Instructor/Admin)
```http
PUT /courses/{courseId}
Authorization: Bearer {token}
```

### Delete Course (Admin)
```http
DELETE /courses/{courseId}
Authorization: Bearer {token}
```

### Enroll in Course
```http
POST /courses/{courseId}/enroll
Authorization: Bearer {token}
```

---

## Categories

### Get All Categories
```http
GET /categories
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Programming",
    "description": "Programming languages and software development",
    "icon": "code",
    "courseCount": 25
  },
  {
    "id": 2,
    "name": "Data Science",
    "description": "Data analysis and machine learning",
    "icon": "analytics",
    "courseCount": 15
  }
]
```

### Create Category (Admin)
```http
POST /admin/categories
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "name": "Machine Learning",
  "description": "Artificial Intelligence and ML algorithms",
  "icon": "psychology"
}
```

---

## Tests

### Get Published Tests
```http
GET /tests?page=0&size=10&category=1&difficulty=INTERMEDIATE
```

**Query Parameters:**
- `page`: Page number
- `size`: Page size
- `category`: Category ID
- `difficulty`: EASY, INTERMEDIATE, HARD

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "JavaScript Basics Quiz",
      "description": "Test your JavaScript fundamentals",
      "category": {
        "id": 1,
        "name": "Programming"
      },
      "difficulty": "INTERMEDIATE",
      "timeLimit": 60,
      "totalMarks": 100,
      "passingMarks": 70,
      "questionCount": 20,
      "attemptCount": 245,
      "averageScore": 78.5,
      "createdBy": {
        "id": 2,
        "name": "Jane Smith"
      },
      "published": true,
      "createdAt": "2024-01-15T10:00:00Z"
    }
  ],
  "totalElements": 12,
  "totalPages": 2
}
```

### Get Test Details
```http
GET /tests/{testId}
Authorization: Bearer {token}
```

### Start Test Session
```http
POST /tests/{testId}/start
Authorization: Bearer {token}
```

**Response:**
```json
{
  "testResultId": 123,
  "test": {
    "id": 1,
    "title": "JavaScript Basics Quiz",
    "timeLimit": 60,
    "totalMarks": 100
  },
  "questions": [
    {
      "id": 1,
      "questionText": "What is the correct way to declare a variable in JavaScript?",
      "questionType": "MULTIPLE_CHOICE",
      "options": ["var x = 5;", "variable x = 5;", "v x = 5;", "declare x = 5;"],
      "points": 5
    }
  ],
  "startTime": "2024-01-20T14:30:00Z",
  "endTime": "2024-01-20T15:30:00Z"
}
```

### Submit Test Answers
```http
POST /tests/{testId}/submit
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "testResultId": 123,
  "answers": [
    {
      "questionId": 1,
      "selectedOption": "var x = 5;",
      "timeSpent": 30
    },
    {
      "questionId": 2,
      "selectedOption": "B",
      "timeSpent": 45
    }
  ]
}
```

**Response:**
```json
{
  "testResult": {
    "id": 123,
    "score": 85,
    "scorePercentage": 85.0,
    "correctAnswers": 17,
    "incorrectAnswers": 3,
    "unanswered": 0,
    "passed": true,
    "timeTaken": 45,
    "status": "COMPLETED"
  },
  "answers": [
    {
      "questionId": 1,
      "selectedOption": "var x = 5;",
      "correctAnswer": "var x = 5;",
      "isCorrect": true,
      "pointsEarned": 5,
      "explanation": "var is the traditional way to declare variables in JavaScript."
    }
  ]
}
```

### Get Test Results
```http
GET /tests/results?userId={userId}&testId={testId}
Authorization: Bearer {token}
```

### Create Test (Instructor/Admin)
```http
POST /tests
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "title": "React Fundamentals Quiz",
  "description": "Test your React knowledge",
  "categoryId": 1,
  "difficulty": "INTERMEDIATE",
  "timeLimit": 90,
  "totalMarks": 150,
  "passingMarks": 105,
  "instructions": "Read each question carefully. No negative marking.",
  "questions": [
    {
      "questionText": "What is JSX?",
      "questionType": "MULTIPLE_CHOICE",
      "options": ["JavaScript XML", "Java Syntax Extension", "JSON XML", "jQuery Extension"],
      "correctAnswer": "JavaScript XML",
      "explanation": "JSX stands for JavaScript XML",
      "points": 5,
      "difficulty": "EASY"
    }
  ]
}
```

---

## Enrollments

### Get User Enrollments
```http
GET /enrollments/my-courses
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "course": {
      "id": 1,
      "title": "JavaScript Fundamentals",
      "instructor": "Jane Smith"
    },
    "enrolledAt": "2024-01-15T10:00:00Z",
    "progress": 75,
    "completed": false,
    "rating": 4.5,
    "review": "Great course with practical examples"
  }
]
```

### Update Enrollment Progress
```http
PUT /enrollments/{enrollmentId}/progress
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "progress": 80,
  "completed": false
}
```

### Rate and Review Course
```http
POST /enrollments/{enrollmentId}/review
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "rating": 5,
  "review": "Excellent course! Learned a lot about JavaScript."
}
```

---

## Analytics (Admin Only)

### Get Analytics Overview
```http
GET /admin/analytics?timeRange=7d
Authorization: Bearer {token}
```

**Query Parameters:**
- `timeRange`: 1d, 7d, 30d, 90d

**Response:**
```json
{
  "overview": {
    "totalUsers": 1250,
    "totalCourses": 45,
    "totalTests": 120,
    "totalEnrollments": 3400
  },
  "userGrowth": [
    {
      "date": "2024-01-15",
      "users": 100
    },
    {
      "date": "2024-01-16",
      "users": 120
    }
  ],
  "coursePopularity": [
    {
      "name": "JavaScript Basics",
      "enrollments": 450
    },
    {
      "name": "React Development",
      "enrollments": 380
    }
  ],
  "testPerformance": [
    {
      "testName": "JS Quiz 1",
      "averageScore": 85.0,
      "totalAttempts": 200
    }
  ],
  "categoryDistribution": [
    {
      "name": "Programming",
      "value": 45,
      "color": "#8884d8"
    },
    {
      "name": "Data Science",
      "value": 25,
      "color": "#82ca9d"
    }
  ]
}
```

### Get User Growth Data
```http
GET /admin/analytics/user-growth?timeRange=30d
Authorization: Bearer {token}
```

### Get Course Analytics
```http
GET /admin/analytics/courses
Authorization: Bearer {token}
```

### Get Test Analytics
```http
GET /admin/analytics/tests
Authorization: Bearer {token}
```

---

## Notifications

### Get User Notifications
```http
GET /notifications?unreadOnly=true
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "type": "course",
    "title": "New Course Available",
    "message": "Check out the new React Advanced course",
    "read": false,
    "createdAt": "2024-01-20T10:00:00Z",
    "relatedId": 5,
    "priority": "normal"
  },
  {
    "id": 2,
    "type": "test",
    "title": "Test Result Available",
    "message": "Your JavaScript quiz results are ready",
    "read": true,
    "createdAt": "2024-01-19T15:30:00Z",
    "relatedId": 12,
    "priority": "high"
  }
]
```

### Mark Notification as Read
```http
PUT /notifications/{notificationId}/read
Authorization: Bearer {token}
```

### Mark All Notifications as Read
```http
PUT /notifications/mark-all-read
Authorization: Bearer {token}
```

### Get Unread Count
```http
GET /notifications/unread-count
Authorization: Bearer {token}
```

**Response:**
```json
{
  "count": 5
}
```

---

## Error Responses

### Standard Error Format
```json
{
  "timestamp": "2024-01-20T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for field 'email': must be a valid email address",
  "path": "/api/auth/register"
}
```

### Common HTTP Status Codes

| Code | Description |
|------|-------------|
| 200  | OK - Request successful |
| 201  | Created - Resource created successfully |
| 400  | Bad Request - Invalid request data |
| 401  | Unauthorized - Authentication required |
| 403  | Forbidden - Insufficient permissions |
| 404  | Not Found - Resource not found |
| 409  | Conflict - Resource already exists |
| 422  | Unprocessable Entity - Validation errors |
| 500  | Internal Server Error - Server error |

### Authentication Errors
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "JWT token is expired or invalid"
}
```

### Validation Errors
```json
{
  "status": 422,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Email is required"
    },
    {
      "field": "password",
      "message": "Password must be at least 8 characters"
    }
  ]
}
```

### Rate Limiting
```json
{
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Please try again later.",
  "retryAfter": 60
}
```

---

## Rate Limits

| Endpoint Type | Rate Limit |
|---------------|------------|
| Authentication | 5 requests/minute |
| Public API | 100 requests/hour |
| Authenticated API | 1000 requests/hour |
| Admin API | 500 requests/hour |

## SDK Examples

### JavaScript/Node.js
```javascript
const API_BASE_URL = 'http://localhost:8080/api';
let authToken = null;

// Login
async function login(email, password) {
  const response = await fetch(`${API_BASE_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  const data = await response.json();
  authToken = data.token;
  return data;
}

// Get courses
async function getCourses(page = 0, size = 10) {
  const response = await fetch(`${API_BASE_URL}/courses?page=${page}&size=${size}`);
  return await response.json();
}

// Authenticated request
async function getUserProfile() {
  const response = await fetch(`${API_BASE_URL}/users/profile`, {
    headers: { 'Authorization': `Bearer ${authToken}` }
  });
  return await response.json();
}
```

### Python
```python
import requests

API_BASE_URL = 'http://localhost:8080/api'
auth_token = None

def login(email, password):
    response = requests.post(f'{API_BASE_URL}/auth/login', json={
        'email': email,
        'password': password
    })
    data = response.json()
    global auth_token
    auth_token = data['token']
    return data

def get_courses(page=0, size=10):
    response = requests.get(f'{API_BASE_URL}/courses', params={
        'page': page,
        'size': size
    })
    return response.json()

def get_user_profile():
    headers = {'Authorization': f'Bearer {auth_token}'}
    response = requests.get(f'{API_BASE_URL}/users/profile', headers=headers)
    return response.json()
```

---

## Webhooks (Future Feature)

### Course Enrollment Webhook
```json
{
  "event": "course.enrolled",
  "timestamp": "2024-01-20T10:30:00Z",
  "data": {
    "userId": 123,
    "courseId": 456,
    "enrollmentId": 789
  }
}
```

### Test Completion Webhook
```json
{
  "event": "test.completed",
  "timestamp": "2024-01-20T10:30:00Z",
  "data": {
    "userId": 123,
    "testId": 456,
    "testResultId": 789,
    "score": 85,
    "passed": true
  }
}
```

---

This API reference provides comprehensive documentation for all EduBook platform endpoints. For additional support, please refer to the other documentation files or contact the development team.