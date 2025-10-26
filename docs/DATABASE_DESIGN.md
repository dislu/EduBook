# EduBook Database Design

## Table of Contents
1. [Overview](#overview)
2. [Database Schema](#database-schema)
3. [Entity Relationship Diagram](#entity-relationship-diagram)
4. [Table Descriptions](#table-descriptions)
5. [Relationships](#relationships)
6. [Indexes and Optimization](#indexes-and-optimization)
7. [Data Migration](#data-migration)
8. [Backup and Recovery](#backup-and-recovery)

---

## Overview

The EduBook database is designed to support a comprehensive educational platform with users, courses, tests, and enrollment management. The database follows relational design principles with proper normalization and referential integrity.

### Database Technologies
- **Development**: H2 in-memory database (for testing and local development)
- **Production**: MySQL 8.0+ or PostgreSQL 13+
- **ORM**: Spring Data JPA with Hibernate
- **Migration**: Flyway or Liquibase for version control
- **Connection Pooling**: HikariCP

### Design Principles
- **Third Normal Form (3NF)**: Eliminates data redundancy
- **Referential Integrity**: Foreign key constraints maintain data consistency
- **Soft Deletes**: Preserve data integrity with logical deletion
- **Audit Trail**: Track creation and modification timestamps
- **Indexing Strategy**: Optimize for common query patterns

---

## Database Schema

### Core Tables Overview

```sql
-- Users and Authentication
users
user_sessions
password_reset_tokens

-- Content Management  
categories
courses
tests
questions
options

-- User Progress and Results
enrollments
test_results
user_answers

-- System Management
notifications
audit_logs
file_uploads
```

---

## Entity Relationship Diagram

```
                    ┌─────────────┐
                    │    User     │
                    ├─────────────┤
                    │ id (PK)     │
                    │ email       │
                    │ username    │
                    │ password    │
                    │ full_name   │
                    │ role        │
                    │ active      │
                    │ created_date│
                    └─────────────┘
                           │
                    ┌──────┴──────┐
                    │             │
            ┌─────────────┐    ┌─────────────┐
            │ Enrollment  │    │   Course    │◄───┐
            ├─────────────┤    ├─────────────┤    │
            │ id (PK)     │    │ id (PK)     │    │
            │ user_id(FK) │◄───│ title       │    │
            │ course_id   │───►│ description │    │
            │ enroll_date │    │ category_id │◄─┐ │
            │ status      │    │ instructor  │◄─┼─┘
            └─────────────┘    │ price       │  │
                               │ duration    │  │
                               │ level       │  │
                               │ created_date│  │
                               └─────────────┘  │
                                      │        │
                        ┌─────────────┴─┐      │
                        │     Test      │      │
                        ├─────────────┤       │
                        │ id (PK)     │       │
                        │ title       │       │
                        │ course_id   │───────┘
                        │ duration    │
                        │ total_marks │
                        │ passing_marks│
                        │ active      │
                        └─────────────┘
                               │
                        ┌──────┴──────┐
                        │   Question  │
                        ├─────────────┤
                        │ id (PK)     │
                        │ test_id(FK) │
                        │ question_text│
                        │ type        │
                        │ options     │
                        │ correct_ans │
                        │ marks       │
                        └─────────────┘
                               │
                     ┌─────────┴─────────┐
            ┌─────────────┐    ┌─────────────┐
            │ TestResult  │    │ UserAnswer  │
            ├─────────────┤    ├─────────────┤
            │ id (PK)     │    │ id (PK)     │
            │ user_id(FK) │    │ user_id(FK) │
            │ test_id(FK) │    │ question_id │
            │ score       │    │ test_result │
            │ total_marks │    │ selected_ans│
            │ percentage  │    │ is_correct  │
            │ start_time  │    │ time_spent  │
            │ end_time    │    └─────────────┘
            │ status      │
            └─────────────┘

    ┌─────────────┐
    │  Category   │
    ├─────────────┤
    │ id (PK)     │
    │ name        │
    │ description │
    │ icon        │
    │ active      │
    └─────────────┘
```

---

## Table Descriptions

### Users Table
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    active BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    phone_number VARCHAR(20),
    date_of_birth DATE,
    bio TEXT,
    profile_image_url VARCHAR(500),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    version BIGINT DEFAULT 0,
    
    -- Indexes
    INDEX idx_users_email (email),
    INDEX idx_users_username (username),
    INDEX idx_users_role (role),
    INDEX idx_users_active (active),
    INDEX idx_users_created_date (created_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Stores user account information for students, instructors, and administrators.

**Key Fields**:
- `id`: Primary key, auto-incrementing
- `email`: Unique email address for login
- `username`: Unique username for display
- `password`: BCrypt hashed password
- `role`: User role (STUDENT, INSTRUCTOR, ADMIN)
- `active`: Soft delete flag
- `version`: Optimistic locking for concurrent updates

### Categories Table
```sql
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(100),
    color VARCHAR(7), -- Hex color code
    sort_order INT DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Indexes
    INDEX idx_categories_name (name),
    INDEX idx_categories_active (active),
    INDEX idx_categories_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Organizes courses into categories for better navigation and filtering.

**Key Fields**:
- `name`: Category display name (e.g., "Programming", "Data Science")
- `icon`: Icon identifier for UI display
- `color`: Theme color for category
- `sort_order`: Display order on frontend

### Courses Table
```sql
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
    video_preview_url VARCHAR(500),
    prerequisites TEXT,
    learning_objectives TEXT,
    active BOOLEAN DEFAULT TRUE,
    featured BOOLEAN DEFAULT FALSE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Foreign Keys
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (instructor_id) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_courses_title (title),
    INDEX idx_courses_category (category_id),
    INDEX idx_courses_instructor (instructor_id),
    INDEX idx_courses_active (active),
    INDEX idx_courses_featured (featured),
    INDEX idx_courses_difficulty (difficulty_level),
    INDEX idx_courses_price (price),
    INDEX idx_courses_created_date (created_date),
    
    -- Composite indexes for common queries
    INDEX idx_courses_category_active (category_id, active),
    INDEX idx_courses_instructor_active (instructor_id, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Stores course information including content, pricing, and metadata.

**Key Fields**:
- `title`: Course display title
- `description`: Detailed course description
- `price`: Course price (0.00 for free courses)
- `difficulty_level`: Beginner, Intermediate, or Advanced
- `prerequisites`: Required knowledge or courses
- `learning_objectives`: What students will learn

### Tests Table
```sql
CREATE TABLE tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(300) NOT NULL,
    description TEXT,
    course_id BIGINT NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 60,
    total_marks INT NOT NULL DEFAULT 100,
    passing_marks INT NOT NULL DEFAULT 60,
    max_attempts INT DEFAULT 3,
    shuffle_questions BOOLEAN DEFAULT TRUE,
    show_results BOOLEAN DEFAULT TRUE,
    show_correct_answers BOOLEAN DEFAULT TRUE,
    start_date TIMESTAMP NULL,
    end_date TIMESTAMP NULL,
    active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Foreign Keys
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_tests_course (course_id),
    INDEX idx_tests_title (title),
    INDEX idx_tests_active (active),
    INDEX idx_tests_dates (start_date, end_date),
    
    -- Composite indexes
    INDEX idx_tests_course_active (course_id, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Defines tests/quizzes associated with courses.

**Key Fields**:
- `duration_minutes`: Time limit for test completion
- `total_marks`: Maximum possible score
- `passing_marks`: Minimum score to pass
- `max_attempts`: Maximum number of attempts allowed
- `shuffle_questions`: Whether to randomize question order

### Questions Table
```sql
CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_type ENUM('MULTIPLE_CHOICE', 'TRUE_FALSE', 'SHORT_ANSWER', 'ESSAY') DEFAULT 'MULTIPLE_CHOICE',
    options JSON, -- Stores answer options as JSON array
    correct_answer VARCHAR(500) NOT NULL,
    marks INT NOT NULL DEFAULT 1,
    explanation TEXT,
    difficulty_level ENUM('EASY', 'MEDIUM', 'HARD') DEFAULT 'MEDIUM',
    sort_order INT DEFAULT 0,
    active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Foreign Keys
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_questions_test (test_id),
    INDEX idx_questions_type (question_type),
    INDEX idx_questions_difficulty (difficulty_level),
    INDEX idx_questions_active (active),
    INDEX idx_questions_sort_order (sort_order),
    
    -- Composite indexes
    INDEX idx_questions_test_active (test_id, active),
    INDEX idx_questions_test_sort (test_id, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Stores individual questions for tests.

**Key Fields**:
- `question_text`: The actual question content
- `question_type`: Type of question (multiple choice, true/false, etc.)
- `options`: JSON array of answer choices
- `correct_answer`: The correct answer value
- `explanation`: Optional explanation shown after answering

### Enrollments Table
```sql
CREATE TABLE enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ACTIVE', 'COMPLETED', 'DROPPED', 'SUSPENDED') DEFAULT 'ACTIVE',
    completion_date TIMESTAMP NULL,
    progress_percentage DECIMAL(5,2) DEFAULT 0.00,
    last_accessed TIMESTAMP NULL,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Foreign Keys
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE ON UPDATE CASCADE,
    
    -- Unique constraint to prevent duplicate enrollments
    UNIQUE KEY uk_enrollment_user_course (user_id, course_id),
    
    -- Indexes
    INDEX idx_enrollments_user (user_id),
    INDEX idx_enrollments_course (course_id),
    INDEX idx_enrollments_status (status),
    INDEX idx_enrollments_date (enrollment_date),
    
    -- Composite indexes for common queries
    INDEX idx_enrollments_user_status (user_id, status),
    INDEX idx_enrollments_course_status (course_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Tracks user enrollment in courses and progress.

**Key Fields**:
- `status`: Current enrollment status
- `progress_percentage`: Course completion percentage
- `completion_date`: When the course was completed
- `last_accessed`: Last time user accessed the course

### Test Results Table
```sql
CREATE TABLE test_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    test_id BIGINT NOT NULL,
    score INT NOT NULL DEFAULT 0,
    total_marks INT NOT NULL,
    percentage DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    passed BOOLEAN DEFAULT FALSE,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NULL,
    time_taken INT, -- Duration in seconds
    status ENUM('IN_PROGRESS', 'COMPLETED', 'ABANDONED', 'TIME_UP') DEFAULT 'IN_PROGRESS',
    attempt_number INT DEFAULT 1,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    
    -- Foreign Keys
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_test_results_user (user_id),
    INDEX idx_test_results_test (test_id),
    INDEX idx_test_results_status (status),
    INDEX idx_test_results_passed (passed),
    INDEX idx_test_results_date (created_date),
    
    -- Composite indexes for analytics
    INDEX idx_test_results_user_test (user_id, test_id),
    INDEX idx_test_results_test_passed (test_id, passed),
    INDEX idx_test_results_user_date (user_id, created_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Records test attempt results and performance data.

**Key Fields**:
- `score`: Points earned in the test
- `percentage`: Score as a percentage
- `passed`: Whether the passing threshold was met
- `attempt_number`: Which attempt this is (1, 2, 3, etc.)
- `time_taken`: Total duration in seconds

### User Answers Table
```sql
CREATE TABLE user_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_result_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    selected_answer TEXT,
    is_correct BOOLEAN DEFAULT FALSE,
    marks_awarded INT DEFAULT 0,
    time_spent INT DEFAULT 0, -- Time spent on this question in seconds
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    FOREIGN KEY (test_result_id) REFERENCES test_results(id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
    
    -- Unique constraint to prevent duplicate answers
    UNIQUE KEY uk_user_answer_result_question (test_result_id, question_id),
    
    -- Indexes
    INDEX idx_user_answers_result (test_result_id),
    INDEX idx_user_answers_question (question_id),
    INDEX idx_user_answers_user (user_id),
    INDEX idx_user_answers_correct (is_correct)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**Purpose**: Stores individual answers submitted by users for each question.

**Key Fields**:
- `selected_answer`: The answer chosen by the user
- `is_correct`: Whether the answer was correct
- `marks_awarded`: Points earned for this answer
- `time_spent`: Time spent on this specific question

---

## Relationships

### One-to-Many Relationships

1. **Category → Courses**: One category can have many courses
2. **User → Courses**: One instructor can teach many courses
3. **Course → Tests**: One course can have many tests
4. **Test → Questions**: One test can have many questions
5. **User → Test Results**: One user can have many test results
6. **Test Result → User Answers**: One test result has many user answers

### Many-to-Many Relationships

1. **Users ↔ Courses**: Through enrollments table
   - A user can enroll in many courses
   - A course can have many enrolled users

### Self-Referencing Relationships

1. **Categories**: Could have parent-child relationships for subcategories (future enhancement)

### Referential Integrity Rules

```sql
-- Prevent deletion of categories with courses
ALTER TABLE courses 
ADD CONSTRAINT fk_courses_category 
FOREIGN KEY (category_id) REFERENCES categories(id) 
ON DELETE RESTRICT ON UPDATE CASCADE;

-- Prevent deletion of instructors with courses
ALTER TABLE courses 
ADD CONSTRAINT fk_courses_instructor 
FOREIGN KEY (instructor_id) REFERENCES users(id) 
ON DELETE RESTRICT ON UPDATE CASCADE;

-- Cascade delete tests when course is deleted
ALTER TABLE tests 
ADD CONSTRAINT fk_tests_course 
FOREIGN KEY (course_id) REFERENCES courses(id) 
ON DELETE CASCADE ON UPDATE CASCADE;

-- Cascade delete questions when test is deleted
ALTER TABLE questions 
ADD CONSTRAINT fk_questions_test 
FOREIGN KEY (test_id) REFERENCES tests(id) 
ON DELETE CASCADE ON UPDATE CASCADE;
```

---

## Indexes and Optimization

### Primary Indexes (Automatic)
- All primary keys are automatically indexed
- Unique constraints create unique indexes

### Secondary Indexes

#### Performance-Critical Indexes
```sql
-- User lookup indexes
CREATE INDEX idx_users_email_active ON users(email, active);
CREATE INDEX idx_users_username_active ON users(username, active);

-- Course search indexes
CREATE INDEX idx_courses_category_active_featured ON courses(category_id, active, featured);
CREATE INDEX idx_courses_instructor_active ON courses(instructor_id, active);
CREATE INDEX idx_courses_difficulty_active ON courses(difficulty_level, active);

-- Full-text search indexes
CREATE FULLTEXT INDEX idx_courses_search ON courses(title, description);

-- Test performance indexes
CREATE INDEX idx_tests_course_active_dates ON tests(course_id, active, start_date, end_date);

-- Question lookup indexes
CREATE INDEX idx_questions_test_active_sort ON questions(test_id, active, sort_order);

-- Enrollment tracking indexes
CREATE INDEX idx_enrollments_user_status_date ON enrollments(user_id, status, enrollment_date);
CREATE INDEX idx_enrollments_course_status_date ON enrollments(course_id, status, enrollment_date);

-- Test results analytics indexes
CREATE INDEX idx_test_results_test_date_passed ON test_results(test_id, created_date, passed);
CREATE INDEX idx_test_results_user_date_score ON test_results(user_id, created_date, score);
```

#### Query-Specific Indexes
```sql
-- Dashboard queries
CREATE INDEX idx_courses_instructor_created ON courses(instructor_id, created_date DESC);
CREATE INDEX idx_test_results_user_recent ON test_results(user_id, created_date DESC);

-- Analytics queries
CREATE INDEX idx_enrollments_date_status ON enrollments(enrollment_date, status);
CREATE INDEX idx_test_results_date_passed ON test_results(created_date, passed);

-- Search and filtering
CREATE INDEX idx_courses_price_range ON courses(price, active);
CREATE INDEX idx_courses_duration_range ON courses(duration_hours, active);
```

### Index Maintenance

#### Monitor Index Usage
```sql
-- Check index usage statistics
SELECT 
    TABLE_SCHEMA,
    TABLE_NAME,
    INDEX_NAME,
    CARDINALITY,
    SUB_PART,
    PACKED,
    NULLABLE,
    INDEX_TYPE
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = 'edubook'
ORDER BY TABLE_NAME, INDEX_NAME;

-- Find unused indexes
SELECT 
    s.TABLE_SCHEMA,
    s.TABLE_NAME,
    s.INDEX_NAME,
    s.CARDINALITY
FROM information_schema.STATISTICS s
LEFT JOIN performance_schema.table_io_waits_summary_by_index_usage i
    ON s.TABLE_SCHEMA = i.OBJECT_SCHEMA
    AND s.TABLE_NAME = i.OBJECT_NAME
    AND s.INDEX_NAME = i.INDEX_NAME
WHERE s.TABLE_SCHEMA = 'edubook'
    AND i.INDEX_NAME IS NULL
    AND s.INDEX_NAME != 'PRIMARY';
```

---

## Data Migration

### Migration Strategy
1. **Version Control**: Use Flyway or Liquibase for database versioning
2. **Backward Compatibility**: Ensure migrations don't break existing functionality
3. **Data Validation**: Validate data integrity after migrations
4. **Rollback Plans**: Always have rollback procedures

### Sample Migration Scripts

#### Initial Schema Creation (V1__Create_initial_schema.sql)
```sql
-- Create users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_active ON users(active);

-- Insert default admin user
INSERT INTO users (email, username, password, full_name, role, active) 
VALUES ('admin@edubook.com', 'admin', '$2a$12$encrypted_password_here', 'System Administrator', 'ADMIN', TRUE);
```

#### Add Email Verification (V2__Add_email_verification.sql)
```sql
-- Add email verification columns
ALTER TABLE users 
ADD COLUMN email_verified BOOLEAN DEFAULT FALSE AFTER active,
ADD COLUMN email_verification_token VARCHAR(255) AFTER email_verified,
ADD COLUMN email_verification_expires TIMESTAMP NULL AFTER email_verification_token;

-- Create index for verification token
CREATE INDEX idx_users_verification_token ON users(email_verification_token);

-- Update existing users to be verified
UPDATE users SET email_verified = TRUE WHERE active = TRUE;
```

#### Add Course Prerequisites (V3__Add_course_prerequisites.sql)
```sql
-- Add prerequisites column to courses
ALTER TABLE courses 
ADD COLUMN prerequisites TEXT AFTER thumbnail_url,
ADD COLUMN learning_objectives TEXT AFTER prerequisites;

-- Create course prerequisites junction table for complex relationships
CREATE TABLE course_prerequisites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    prerequisite_course_id BIGINT NOT NULL,
    required BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (prerequisite_course_id) REFERENCES courses(id) ON DELETE CASCADE,
    
    UNIQUE KEY uk_course_prerequisites (course_id, prerequisite_course_id),
    INDEX idx_course_prerequisites_course (course_id),
    INDEX idx_course_prerequisites_prereq (prerequisite_course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### Migration Best Practices

#### Safe Column Additions
```sql
-- Safe: Adding nullable columns
ALTER TABLE users ADD COLUMN phone_number VARCHAR(20) NULL;

-- Safe: Adding columns with defaults
ALTER TABLE courses ADD COLUMN featured BOOLEAN DEFAULT FALSE;

-- Safe: Adding indexes
CREATE INDEX idx_courses_featured ON courses(featured);
```

#### Safe Column Modifications
```sql
-- Extend varchar length (safe if increasing)
ALTER TABLE users MODIFY COLUMN full_name VARCHAR(300) NOT NULL;

-- Change column to be more permissive
ALTER TABLE courses MODIFY COLUMN price DECIMAL(12,2) DEFAULT 0.00;
```

#### Risky Operations (Require Careful Planning)
```sql
-- Dropping columns (ensure not used in application)
-- ALTER TABLE users DROP COLUMN old_column;

-- Renaming columns (requires application updates)
-- ALTER TABLE courses CHANGE old_name new_name VARCHAR(255);

-- Adding NOT NULL constraints to existing columns
-- 1. Add column as nullable
-- 2. Populate with data
-- 3. Make NOT NULL
ALTER TABLE users ADD COLUMN new_required_field VARCHAR(100) NULL;
UPDATE users SET new_required_field = 'default_value' WHERE new_required_field IS NULL;
ALTER TABLE users MODIFY COLUMN new_required_field VARCHAR(100) NOT NULL;
```

---

## Backup and Recovery

### Backup Strategy

#### Full Backups
```sql
-- MySQL full backup
mysqldump --single-transaction --routines --triggers --all-databases > edubook_full_backup_$(date +%Y%m%d_%H%M%S).sql

-- PostgreSQL full backup
pg_dump edubook > edubook_full_backup_$(date +%Y%m%d_%H%M%S).sql
```

#### Incremental Backups
```sql
-- MySQL binary log backups (for point-in-time recovery)
mysqlbinlog --start-datetime="2023-01-01 00:00:00" --stop-datetime="2023-01-01 23:59:59" mysql-bin.000001 > incremental_backup.sql
```

#### Table-Specific Backups
```sql
-- Backup critical tables
mysqldump --single-transaction edubook users courses tests test_results > critical_tables_backup.sql

-- Backup user data only
mysqldump --single-transaction --where="created_date >= '2023-01-01'" edubook users enrollments test_results > recent_user_data.sql
```

### Recovery Procedures

#### Full Database Recovery
```sql
-- MySQL restore
mysql edubook < edubook_full_backup_20231201_120000.sql

-- PostgreSQL restore
psql edubook < edubook_full_backup_20231201_120000.sql
```

#### Point-in-Time Recovery
```sql
-- Restore full backup
mysql edubook < full_backup.sql

-- Apply binary logs up to specific time
mysqlbinlog --stop-datetime="2023-12-01 14:30:00" mysql-bin.000001 mysql-bin.000002 | mysql edubook
```

#### Table-Level Recovery
```sql
-- Create temporary database
CREATE DATABASE edubook_temp;

-- Restore backup to temporary database
mysql edubook_temp < backup.sql

-- Copy specific table data
INSERT INTO edubook.users SELECT * FROM edubook_temp.users WHERE id > 1000;

-- Drop temporary database
DROP DATABASE edubook_temp;
```

### Automated Backup Script
```bash
#!/bin/bash
# automated_backup.sh

DB_NAME="edubook"
BACKUP_DIR="/var/backups/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="${BACKUP_DIR}/edubook_backup_${DATE}.sql"

# Create backup directory if it doesn't exist
mkdir -p $BACKUP_DIR

# Perform backup
mysqldump --single-transaction --routines --triggers $DB_NAME > $BACKUP_FILE

# Compress backup
gzip $BACKUP_FILE

# Remove backups older than 30 days
find $BACKUP_DIR -name "edubook_backup_*.sql.gz" -mtime +30 -delete

# Upload to cloud storage (optional)
# aws s3 cp ${BACKUP_FILE}.gz s3://backup-bucket/database/

echo "Backup completed: ${BACKUP_FILE}.gz"
```

---

This comprehensive database design document provides complete guidance for understanding, implementing, and maintaining the EduBook database schema with best practices for performance, security, and reliability.