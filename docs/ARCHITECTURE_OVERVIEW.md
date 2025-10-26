# EduBook System Architecture Overview

## Table of Contents
1. [Overview](#overview)
2. [System Components](#system-components)
3. [High-Level Architecture](#high-level-architecture)
4. [Technology Stack](#technology-stack)
5. [Related Documentation](#related-documentation)

---

## Overview

EduBook is a modern educational platform built using a microservices-oriented approach with a clear separation between frontend and backend components. The system follows industry best practices for security, scalability, and maintainability.

### Key Architectural Principles

1. **Separation of Concerns**: Clear boundaries between presentation, business logic, and data layers
2. **Modularity**: Loosely coupled, highly cohesive components
3. **Scalability**: Horizontal scaling capabilities for individual services
4. **Security**: Defense-in-depth security approach
5. **Maintainability**: Clean code practices and comprehensive documentation
6. **Testability**: Extensive unit and integration testing capabilities

---

## System Components

### Frontend Layer
- **React Single Page Application (SPA)**
- **Technology**: React 18, Material-UI, React Router
- **Location**: `edubook-frontend/`

### Backend Layer
- **Spring Boot Application**
- **Technology**: Spring Boot 2.7.18, Spring Security, Spring Data JPA
- **Location**: `edubook-backend/`

### Data Layer
- **Development**: H2 in-memory database
- **Production**: MySQL 8.0 or PostgreSQL
- **ORM**: Spring Data JPA with Hibernate

---

## High-Level Architecture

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

### Frontend Technologies

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Framework | React | 18.2+ | UI framework |
| UI Library | Material-UI | 5.10+ | Component library |
| Routing | React Router | 6.4+ | Client-side routing |
| HTTP Client | Axios | 0.27+ | API communication |
| Build Tool | Create React App | 5.0+ | Build and development |
| Package Manager | npm | 8.0+ | Dependency management |

---

## Related Documentation

For detailed information on specific aspects of the system, refer to these specialized documents:

### Architecture & Design
- **[Frontend Architecture](FRONTEND_ARCHITECTURE.md)** - React components, state management, routing
- **[Backend Architecture](BACKEND_ARCHITECTURE.md)** - Spring Boot structure, services, repositories
- **[Database Design](DATABASE_DESIGN.md)** - Schema, relationships, optimization

### Development & Operations
- **[API Reference](API_REFERENCE.md)** - Complete API documentation
- **[Development Setup](DEVELOPMENT_SETUP.md)** - Environment setup and workflows
- **[Deployment Guide](DEPLOYMENT_GUIDE.md)** - Production deployment procedures

### Security & Compliance
- **[Security Guide](SECURITY_GUIDE.md)** - Security implementation and best practices
- **[Authentication Guide](AUTHENTICATION_GUIDE.md)** - JWT implementation and user management

### Maintenance & Support
- **[User Guide](USER_GUIDE.md)** - End-user documentation
- **[Testing Guide](TESTING_GUIDE.md)** - Testing strategies and procedures
- **[Troubleshooting Guide](TROUBLESHOOTING_GUIDE.md)** - Common issues and solutions

---

This overview provides a high-level understanding of the EduBook system architecture. For implementation details, configuration specifics, and operational procedures, please refer to the specialized documentation linked above.