# EduBook Log Checking Guide

## Table of Contents
1. [Log Overview](#log-overview)
2. [Backend Log Locations](#backend-log-locations)
3. [Frontend Log Locations](#frontend-log-locations)
4. [Database Log Locations](#database-log-locations)
5. [Log Analysis Commands](#log-analysis-commands)
6. [Error Pattern Recognition](#error-pattern-recognition)
7. [Real-Time Log Monitoring](#real-time-log-monitoring)
8. [Log Configuration](#log-configuration)
9. [Troubleshooting Common Issues](#troubleshooting-common-issues)
10. [Log Maintenance](#log-maintenance)

---

## Log Overview

The EduBook platform generates logs at multiple layers. This guide helps you locate, analyze, and interpret these logs for debugging and monitoring purposes.

### Log Types in EduBook
- **Application Logs**: Spring Boot backend application logs
- **Security Logs**: Authentication, authorization, and security events
- **Database Logs**: H2 console logs and SQL execution logs
- **Frontend Logs**: React application errors and network requests
- **System Logs**: Server and infrastructure logs
- **Build Logs**: Maven and npm build/compilation logs

### Log Levels
```
TRACE < DEBUG < INFO < WARN < ERROR < FATAL
```

---

## Backend Log Locations

### 1. Application Log Files

#### Default Spring Boot Logging Location
```
File: logs/application.log
Path: C:\Users\SiAr189\Downloads\text-book\edubook-backend\logs\application.log
```

**Check if log file exists:**
```powershell
# Navigate to backend directory
cd "C:\Users\SiAr189\Downloads\text-book\edubook-backend"

# Check for logs directory
Test-Path "logs"

# List all log files
Get-ChildItem -Path "logs" -Filter "*.log" -ErrorAction SilentlyContinue
```

#### Security Log File
```
File: logs/security.log
Path: C:\Users\SiAr189\Downloads\text-book\edubook-backend\logs\security.log
Content: Authentication, authorization, security events
```

#### Console Output (if log files don't exist)
When running `mvn spring-boot:run`, all logs appear in the terminal:
```powershell
# Run with output capture
cd "C:\Users\SiAr189\Downloads\text-book\edubook-backend"
mvn spring-boot:run 2>&1 | Tee-Object -FilePath "console-output.log"
```

### 2. Maven Build Logs

#### Compilation Errors
```powershell
# Capture Maven compilation output
mvn clean compile 2>&1 | Tee-Object -FilePath "maven-build.log"

# Check for specific errors
mvn clean compile 2>&1 | Select-String "ERROR"
```

#### Dependency Issues
```powershell
# Check dependency resolution
mvn dependency:tree > dependency-tree.log

# Check for conflicts
mvn dependency:analyze > dependency-analysis.log
```

---

## Frontend Log Locations

### 1. Browser Console Logs

#### Accessing Browser Console
1. **Chrome/Edge**: Press `F12` or `Ctrl+Shift+I`
2. **Firefox**: Press `F12` or `Ctrl+Shift+K`
3. Navigate to **Console** tab

#### Console Log Types
```javascript
// Error messages (red)
console.error("API call failed");

// Warning messages (yellow)
console.warn("Deprecated function used");

// Info messages (blue)
console.info("User logged in");

// Debug messages
console.log("Debug information");
```

### 2. Network Request Logs

#### Accessing Network Logs
1. Open **Developer Tools** (`F12`)
2. Go to **Network** tab
3. Reload page or trigger actions
4. Look for failed requests (red status codes)

#### Common Network Issues
- **404 Not Found**: API endpoint doesn't exist
- **500 Internal Server Error**: Backend application error
- **CORS Error**: Cross-origin request blocked
- **401 Unauthorized**: Authentication required
- **403 Forbidden**: Insufficient permissions

### 3. NPM/React Build Logs

#### Development Server Logs
```powershell
# Navigate to frontend directory
cd "C:\Users\SiAr189\Downloads\text-book\edubook-frontend"

# Start with output capture
npm start 2>&1 | Tee-Object -FilePath "npm-start.log"
```

#### Build Process Logs
```powershell
# Production build with logs
npm run build 2>&1 | Tee-Object -FilePath "npm-build.log"

# Check for build errors
npm run build 2>&1 | Select-String "ERROR"
```

---

## Database Log Locations

### 1. H2 Database Logs (Development)

#### H2 Console Access
```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: (leave empty)
```

#### SQL Execution Logs
Enable SQL logging in `application.properties`:
```properties
# Show SQL statements
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Log SQL parameters
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

### 2. MySQL Logs (Production)

#### Error Log Location
```
Windows: C:\ProgramData\MySQL\MySQL Server 8.0\Data\hostname.err
Linux: /var/log/mysql/error.log
```

#### Query Log
```sql
-- Enable general query log
SET GLOBAL general_log = 'ON';
SET GLOBAL general_log_file = 'C:/mysql-logs/general.log';
```

---

## Log Analysis Commands

### PowerShell Commands for Log Analysis

#### 1. Basic Log Reading
```powershell
# Read entire log file
Get-Content "logs/application.log"

# Read last 50 lines
Get-Content "logs/application.log" -Tail 50

# Read first 20 lines
Get-Content "logs/application.log" -Head 20
```

#### 2. Error Filtering
```powershell
# Find all ERROR level logs
Get-Content "logs/application.log" | Select-String "ERROR"

# Find errors in last hour
Get-Content "logs/application.log" | Select-String "ERROR" | Select-Object -Last 20

# Find specific error types
Get-Content "logs/application.log" | Select-String "NullPointerException"
Get-Content "logs/application.log" | Select-String "SQLException"
Get-Content "logs/application.log" | Select-String "Authentication"
```

#### 3. Time-Based Filtering
```powershell
# Find logs from today
$today = Get-Date -Format "yyyy-MM-dd"
Get-Content "logs/application.log" | Select-String $today

# Find logs from specific time range
Get-Content "logs/application.log" | Select-String "2023-12-01 1[0-5]:"
```

#### 4. Pattern Matching
```powershell
# Find authentication failures
Get-Content "logs/application.log" | Select-String -Pattern "Authentication failed|Bad credentials|Access denied"

# Find database connection issues
Get-Content "logs/application.log" | Select-String -Pattern "Connection refused|SQLException|Database"

# Find performance issues
Get-Content "logs/application.log" | Select-String -Pattern "timeout|slow|performance"
```

### Advanced Log Analysis

#### 1. Error Statistics
```powershell
# Count error occurrences
(Get-Content "logs/application.log" | Select-String "ERROR").Count

# Group errors by type
Get-Content "logs/application.log" | Select-String "ERROR" | 
ForEach-Object { ($_ -split '\s+')[4] } | Group-Object | Sort-Object Count -Descending
```

#### 2. Multi-File Analysis
```powershell
# Search across all log files
Get-ChildItem -Path "logs" -Filter "*.log" | ForEach-Object {
    Write-Host "=== $($_.Name) ==="
    Get-Content $_.FullName | Select-String "ERROR" | Select-Object -First 5
}
```

#### 3. Export Analysis Results
```powershell
# Export errors to file
Get-Content "logs/application.log" | Select-String "ERROR" | 
Out-File -FilePath "error-analysis-$(Get-Date -Format 'yyyyMMdd-HHmm').txt"
```

---

## Error Pattern Recognition

### Backend Error Patterns

#### 1. Application Startup Errors
```log
ERROR - Port 8080 was already in use
ERROR - Failed to configure a DataSource
ERROR - Cannot determine embedded database driver class
ERROR - Bean creation failed
```

**Quick Check:**
```powershell
Get-Content "logs/application.log" | Select-String -Pattern "Failed to start|Port.*already in use|Bean creation failed"
```

#### 2. Database Connection Errors
```log
ERROR - Connection refused
ERROR - Communications link failure
ERROR - Access denied for user
ERROR - Table doesn't exist
```

**Quick Check:**
```powershell
Get-Content "logs/application.log" | Select-String -Pattern "Connection|SQLException|Database|Table"
```

#### 3. Authentication/Security Errors
```log
ERROR - Authentication failed
ERROR - Access denied
ERROR - JWT token is expired
ERROR - Bad credentials
```

**Quick Check:**
```powershell
Get-Content "logs/application.log" | Select-String -Pattern "Authentication|Access denied|JWT|Bad credentials"
```

#### 4. API/Controller Errors
```log
ERROR - MethodArgumentNotValidException
ERROR - HttpRequestMethodNotSupportedException
ERROR - MissingServletRequestParameterException
ERROR - DataIntegrityViolationException
```

**Quick Check:**
```powershell
Get-Content "logs/application.log" | Select-String -Pattern "Exception.*Controller|HTTP.*Exception|Validation"
```

### Frontend Error Patterns

#### Browser Console Errors
```javascript
// Network errors
"Failed to fetch"
"ERR_CONNECTION_REFUSED"
"CORS policy"

// JavaScript errors
"TypeError: Cannot read property"
"ReferenceError: variable is not defined"
"SyntaxError: Unexpected token"

// React errors
"Warning: Each child in a list should have a unique key"
"Error: Element type is invalid"
```

---

## Real-Time Log Monitoring

### PowerShell Real-Time Monitoring

#### 1. Tail Log Files
```powershell
# Monitor application log in real-time
Get-Content "logs/application.log" -Wait -Tail 10

# Monitor with error highlighting
Get-Content "logs/application.log" -Wait | Where-Object { $_ -match "ERROR|WARN" }
```

#### 2. Multi-File Monitoring
```powershell
# Monitor multiple log files
$jobs = @()
$jobs += Start-Job -ScriptBlock { Get-Content "logs/application.log" -Wait -Tail 5 }
$jobs += Start-Job -ScriptBlock { Get-Content "logs/security.log" -Wait -Tail 5 }

# Check job outputs
Receive-Job -Job $jobs[0] -Keep
Receive-Job -Job $jobs[1] -Keep
```

#### 3. Filtered Real-Time Monitoring
```powershell
# Monitor only errors and warnings
Get-Content "logs/application.log" -Wait | ForEach-Object {
    if ($_ -match "ERROR") { Write-Host $_ -ForegroundColor Red }
    elseif ($_ -match "WARN") { Write-Host $_ -ForegroundColor Yellow }
    elseif ($_ -match "INFO") { Write-Host $_ -ForegroundColor Green }
}
```

### Browser Real-Time Monitoring

#### Console Monitoring Script
```javascript
// Add to browser console for real-time monitoring
const originalLog = console.log;
const originalError = console.error;
const originalWarn = console.warn;

console.log = function(...args) {
    originalLog.apply(console, [`[${new Date().toISOString()}] LOG:`, ...args]);
};

console.error = function(...args) {
    originalError.apply(console, [`[${new Date().toISOString()}] ERROR:`, ...args]);
};

console.warn = function(...args) {
    originalWarn.apply(console, [`[${new Date().toISOString()}] WARN:`, ...args]);
};
```

---

## Log Configuration

### Backend Log Configuration

#### 1. Logback Configuration (logback-spring.xml)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Console Appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/application.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <maxFileSize>50MB</maxFileSize>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
    </appender>
    
    <!-- Security Log Appender -->
    <appender name="SECURITY_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/security.log</file>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} %-5level [%thread] %logger - %msg%n</pattern>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/security.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
    </appender>
    
    <!-- Root Logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
    
    <!-- Security Logger -->
    <logger name="SECURITY" level="INFO" additivity="false">
        <appender-ref ref="SECURITY_FILE"/>
    </logger>
    
    <!-- Package-specific loggers -->
    <logger name="com.edubook" level="DEBUG"/>
    <logger name="org.springframework.security" level="DEBUG"/>
    <logger name="org.hibernate.SQL" level="DEBUG"/>
</configuration>
```

#### 2. Application Properties Configuration
```properties
# Logging configuration
logging.level.com.edubook=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Log file configuration
logging.file.name=logs/application.log
logging.file.max-size=50MB
logging.file.max-history=30

# Console output
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

### Frontend Log Configuration

#### 1. Console Configuration
```javascript
// src/utils/logger.js
const isDevelopment = process.env.NODE_ENV === 'development';

export const logger = {
  log: (...args) => {
    if (isDevelopment) {
      console.log(`[${new Date().toISOString()}]`, ...args);
    }
  },
  
  error: (...args) => {
    console.error(`[${new Date().toISOString()}]`, ...args);
  },
  
  warn: (...args) => {
    if (isDevelopment) {
      console.warn(`[${new Date().toISOString()}]`, ...args);
    }
  }
};
```

#### 2. Axios Request/Response Logging
```javascript
// src/config/axios.js
import axios from 'axios';

// Request interceptor
axios.interceptors.request.use(
  config => {
    console.log('API Request:', {
      method: config.method,
      url: config.url,
      data: config.data
    });
    return config;
  },
  error => {
    console.error('Request Error:', error);
    return Promise.reject(error);
  }
);

// Response interceptor
axios.interceptors.response.use(
  response => {
    console.log('API Response:', {
      status: response.status,
      url: response.config.url,
      data: response.data
    });
    return response;
  },
  error => {
    console.error('Response Error:', {
      status: error.response?.status,
      url: error.config?.url,
      message: error.message,
      data: error.response?.data
    });
    return Promise.reject(error);
  }
);
```

---

## Troubleshooting Common Issues

### Issue 1: No Log Files Generated

#### Problem
```powershell
PS> Test-Path "logs"
False
```

#### Solution
1. **Create logs directory:**
```powershell
New-Item -ItemType Directory -Path "logs" -Force
```

2. **Check logback configuration:**
```xml
<!-- Ensure correct file path -->
<file>logs/application.log</file>
```

3. **Verify permissions:**
```powershell
# Check if application can write to directory
New-Item -ItemType File -Path "logs/test.log" -Force
Remove-Item "logs/test.log"
```

### Issue 2: Log Files Too Large

#### Problem
```powershell
PS> (Get-Item "logs/application.log").Length / 1MB
250  # File is 250MB
```

#### Solution
1. **Configure log rotation:**
```xml
<rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
    <fileNamePattern>logs/application.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
    <maxFileSize>50MB</maxFileSize>
    <maxHistory>30</maxHistory>
</rollingPolicy>
```

2. **Archive old logs:**
```powershell
# Compress logs older than 7 days
Get-ChildItem "logs/*.log" | Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-7) } |
ForEach-Object { 
    Compress-Archive -Path $_.FullName -DestinationPath "$($_.BaseName).zip"
    Remove-Item $_.FullName
}
```

### Issue 3: Cannot Access H2 Console

#### Problem
```
Error: Whitelabel Error Page
```

#### Solution
1. **Enable H2 console:**
```properties
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

2. **Check security configuration:**
```java
.requestMatchers("/h2-console/**").permitAll()
.headers().frameOptions().disable()
```

### Issue 4: Too Much Debug Information

#### Problem
```
Logs are flooded with DEBUG messages
```

#### Solution
1. **Adjust log levels:**
```properties
# Production settings
logging.level.com.edubook=INFO
logging.level.org.hibernate.SQL=WARN
logging.level.org.springframework=WARN
```

2. **Use profile-specific configuration:**
```properties
# application-production.properties
logging.level.root=WARN
logging.level.com.edubook=INFO
```

---

## Log Maintenance

### Daily Maintenance Tasks

#### 1. Check Log File Sizes
```powershell
# Check all log files
Get-ChildItem "logs/*.log" | Select-Object Name, @{Name="SizeMB";Expression={[math]::Round($_.Length/1MB,2)}}
```

#### 2. Archive Old Logs
```powershell
# Archive logs older than 7 days
$archiveDate = (Get-Date).AddDays(-7)
Get-ChildItem "logs/*.log" | Where-Object { $_.LastWriteTime -lt $archiveDate } |
ForEach-Object {
    $zipPath = "logs/archive/$($_.BaseName)-$(Get-Date -Format 'yyyyMMdd').zip"
    Compress-Archive -Path $_.FullName -DestinationPath $zipPath
    Remove-Item $_.FullName
}
```

#### 3. Clean Console Output Files
```powershell
# Remove temporary log files
Remove-Item "*.log" -ErrorAction SilentlyContinue
Remove-Item "console-output.log" -ErrorAction SilentlyContinue
Remove-Item "maven-build.log" -ErrorAction SilentlyContinue
```

### Weekly Maintenance Tasks

#### 1. Log Analysis Report
```powershell
# Generate weekly error report
$startDate = (Get-Date).AddDays(-7).ToString("yyyy-MM-dd")
$errorReport = Get-Content "logs/application.log" | 
    Select-String "ERROR" | 
    Where-Object { $_ -match $startDate }

$errorReport | Out-File "logs/weekly-error-report-$(Get-Date -Format 'yyyyMMdd').txt"
```

#### 2. Disk Space Monitoring
```powershell
# Check available disk space
Get-WmiObject -Class Win32_LogicalDisk | 
Select-Object DeviceID, @{Name="FreeSpaceGB";Expression={[math]::Round($_.FreeSpace/1GB,2)}}
```

### Automated Log Maintenance Script
```powershell
# log-maintenance.ps1
param(
    [int]$DaysToKeep = 30,
    [string]$LogPath = "logs"
)

Write-Host "Starting log maintenance..." -ForegroundColor Green

# Create archive directory
$archivePath = Join-Path $LogPath "archive"
if (!(Test-Path $archivePath)) {
    New-Item -ItemType Directory -Path $archivePath -Force
}

# Archive old logs
$cutoffDate = (Get-Date).AddDays(-$DaysToKeep)
Get-ChildItem "$LogPath/*.log" | Where-Object { $_.LastWriteTime -lt $cutoffDate } |
ForEach-Object {
    $zipFile = Join-Path $archivePath "$($_.BaseName)-$(Get-Date -Format 'yyyyMMdd').zip"
    Compress-Archive -Path $_.FullName -DestinationPath $zipFile -Force
    Remove-Item $_.FullName
    Write-Host "Archived: $($_.Name)" -ForegroundColor Yellow
}

# Clean up old archives (keep for 90 days)
$archiveCutoff = (Get-Date).AddDays(-90)
Get-ChildItem "$archivePath/*.zip" | Where-Object { $_.LastWriteTime -lt $archiveCutoff } |
ForEach-Object {
    Remove-Item $_.FullName
    Write-Host "Removed old archive: $($_.Name)" -ForegroundColor Red
}

Write-Host "Log maintenance completed." -ForegroundColor Green
```

---

This comprehensive log checking guide provides all the tools and procedures needed to effectively monitor, analyze, and maintain logs in the EduBook platform. Use this guide to quickly identify and resolve issues across all components of the system.