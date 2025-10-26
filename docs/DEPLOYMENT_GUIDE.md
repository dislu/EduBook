# EduBook Deployment Guide

## Table of Contents
1. [Overview](#overview)
2. [Prerequisites](#prerequisites)
3. [Production Environment Setup](#production-environment-setup)
4. [Database Setup](#database-setup)
5. [Backend Deployment](#backend-deployment)
6. [Frontend Deployment](#frontend-deployment)
7. [SSL Configuration](#ssl-configuration)
8. [Monitoring & Logging](#monitoring--logging)
9. [Backup Strategies](#backup-strategies)
10. [CI/CD Pipeline](#cicd-pipeline)
11. [Security Hardening](#security-hardening)
12. [Troubleshooting](#troubleshooting)

---

## Overview

This guide covers deploying EduBook to production environments including cloud providers (AWS, Azure, GCP), VPS, and on-premises servers.

### Architecture Overview
```
[Load Balancer] → [Frontend (Nginx)] → [Backend (Spring Boot)] → [Database]
                                    → [File Storage]
                                    → [Redis Cache]
```

### Deployment Options
1. **Cloud Deployment**: AWS, Azure, Google Cloud Platform
2. **VPS Deployment**: DigitalOcean, Linode, Vultr
3. **On-Premises**: Physical or virtual servers
4. **Container Deployment**: Docker, Kubernetes
5. **Serverless**: AWS Lambda, Azure Functions

---

## Prerequisites

### System Requirements

#### Minimum Requirements
- **CPU**: 2 vCPUs
- **RAM**: 4GB
- **Storage**: 50GB SSD
- **Network**: 100 Mbps
- **OS**: Ubuntu 20.04 LTS or CentOS 8

#### Recommended Requirements
- **CPU**: 4 vCPUs
- **RAM**: 8GB
- **Storage**: 100GB SSD
- **Network**: 1 Gbps
- **OS**: Ubuntu 22.04 LTS

#### For High Traffic (1000+ concurrent users)
- **CPU**: 8+ vCPUs
- **RAM**: 16+ GB
- **Storage**: 200+ GB SSD
- **Load Balancer**: Required
- **Database**: Dedicated server or managed service

### Required Software
- Java 11 or higher
- Node.js 16+ and npm
- Nginx or Apache HTTP Server
- MySQL 8.0 or PostgreSQL 13+
- Redis (optional, for caching)
- SSL Certificate (Let's Encrypt or commercial)

---

## Production Environment Setup

### 1. Server Preparation (Ubuntu 22.04)

```bash
# Update system packages
sudo apt update && sudo apt upgrade -y

# Install essential packages
sudo apt install -y curl wget git unzip software-properties-common

# Create application user
sudo adduser edubook
sudo usermod -aG sudo edubook
sudo su - edubook
```

### 2. Java Installation

```bash
# Install OpenJDK 11
sudo apt install -y openjdk-11-jdk

# Verify installation
java -version
javac -version

# Set JAVA_HOME
echo 'export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64' >> ~/.bashrc
source ~/.bashrc
```

### 3. Node.js Installation

```bash
# Install Node.js 18 LTS
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install -y nodejs

# Verify installation
node --version
npm --version

# Install PM2 for process management
sudo npm install -g pm2
```

### 4. Nginx Installation

```bash
# Install Nginx
sudo apt install -y nginx

# Enable and start Nginx
sudo systemctl enable nginx
sudo systemctl start nginx

# Verify installation
sudo systemctl status nginx
```

---

## Database Setup

### MySQL Setup

#### 1. Installation
```bash
# Install MySQL 8.0
sudo apt install -y mysql-server mysql-client

# Secure installation
sudo mysql_secure_installation

# Start and enable MySQL
sudo systemctl start mysql
sudo systemctl enable mysql
```

#### 2. Database Configuration
```sql
-- Connect to MySQL
sudo mysql -u root -p

-- Create database and user
CREATE DATABASE edubook CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'edubook'@'localhost' IDENTIFIED BY 'secure_password_here';
GRANT ALL PRIVILEGES ON edubook.* TO 'edubook'@'localhost';
FLUSH PRIVILEGES;

-- Configure for production
SET GLOBAL innodb_buffer_pool_size = 1073741824; -- 1GB
SET GLOBAL max_connections = 300;
SET GLOBAL query_cache_size = 67108864; -- 64MB
```

#### 3. MySQL Configuration File (/etc/mysql/mysql.conf.d/mysqld.cnf)
```ini
[mysqld]
# Basic Settings
pid-file        = /var/run/mysqld/mysqld.pid
socket          = /var/run/mysqld/mysqld.sock
datadir         = /var/lib/mysql
log-error       = /var/log/mysql/error.log

# Performance Tuning
innodb_buffer_pool_size = 1G
innodb_log_file_size = 256M
innodb_log_buffer_size = 32M
innodb_flush_log_at_trx_commit = 2
max_connections = 300
query_cache_size = 64M
query_cache_type = 1

# Security
bind-address = 127.0.0.1
skip-name-resolve
local-infile = 0

# Logging
slow_query_log = 1
slow_query_log_file = /var/log/mysql/slow.log
long_query_time = 2
log_queries_not_using_indexes = 1
```

### PostgreSQL Setup (Alternative)

#### 1. Installation
```bash
# Install PostgreSQL 14
sudo apt install -y postgresql postgresql-contrib

# Start and enable PostgreSQL
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### 2. Database Configuration
```sql
-- Switch to postgres user
sudo -u postgres psql

-- Create database and user
CREATE DATABASE edubook;
CREATE USER edubook WITH PASSWORD 'secure_password_here';
GRANT ALL PRIVILEGES ON DATABASE edubook TO edubook;

-- Configure for production
ALTER SYSTEM SET shared_buffers = '256MB';
ALTER SYSTEM SET effective_cache_size = '1GB';
ALTER SYSTEM SET maintenance_work_mem = '64MB';
ALTER SYSTEM SET checkpoint_completion_target = 0.9;
ALTER SYSTEM SET wal_buffers = '16MB';
SELECT pg_reload_conf();
```

### Redis Setup (Caching)

```bash
# Install Redis
sudo apt install -y redis-server

# Configure Redis (/etc/redis/redis.conf)
sudo nano /etc/redis/redis.conf

# Key configurations:
# maxmemory 256mb
# maxmemory-policy allkeys-lru
# bind 127.0.0.1
# requirepass secure_redis_password

# Start and enable Redis
sudo systemctl start redis-server
sudo systemctl enable redis-server

# Test Redis connection
redis-cli ping
```

---

## Backend Deployment

### 1. Application Preparation

```bash
# Create application directories
sudo mkdir -p /opt/edubook/backend
sudo mkdir -p /opt/edubook/logs
sudo mkdir -p /opt/edubook/uploads
sudo chown -R edubook:edubook /opt/edubook
```

### 2. Build Application

```bash
# Clone repository
cd /opt/edubook
git clone https://github.com/yourusername/edubook.git .

# Build backend
cd backend
./mvnw clean package -DskipTests

# Copy JAR file
cp target/edubook-backend-*.jar /opt/edubook/backend/app.jar
```

### 3. Production Configuration

Create `/opt/edubook/backend/application-prod.properties`:
```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/api

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/edubook?useSSL=true&serverTimezone=UTC
spring.datasource.username=edubook
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false

# Connection Pool
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.connection-timeout=20000

# Security
jwt.secret=${JWT_SECRET}
jwt.expiration=86400000

# File Upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
file.upload-dir=/opt/edubook/uploads

# Redis Configuration (if using Redis)
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=${REDIS_PASSWORD}
spring.redis.timeout=2000ms
spring.redis.lettuce.pool.max-active=8
spring.redis.lettuce.pool.max-idle=8
spring.redis.lettuce.pool.min-idle=0

# Email Configuration
spring.mail.host=${SMTP_HOST}
spring.mail.port=${SMTP_PORT}
spring.mail.username=${SMTP_USERNAME}
spring.mail.password=${SMTP_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Logging Configuration
logging.level.com.edubook=INFO
logging.level.org.springframework.security=WARN
logging.file.name=/opt/edubook/logs/application.log
logging.file.max-size=10MB
logging.file.max-history=30
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# Actuator Configuration
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when-authorized
management.metrics.export.prometheus.enabled=true
```

### 4. Environment Variables

Create `/opt/edubook/backend/.env`:
```bash
DB_PASSWORD=secure_database_password
JWT_SECRET=very-long-secure-jwt-secret-key-minimum-256-bits
REDIS_PASSWORD=secure_redis_password
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your-email@company.com
SMTP_PASSWORD=your-app-password
```

### 5. Systemd Service

Create `/etc/systemd/system/edubook-backend.service`:
```ini
[Unit]
Description=EduBook Backend Application
After=network.target mysql.service

[Service]
Type=simple
User=edubook
Group=edubook
WorkingDirectory=/opt/edubook/backend
ExecStart=/usr/bin/java -jar -Dspring.profiles.active=prod app.jar
EnvironmentFile=/opt/edubook/backend/.env
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

# Security settings
NoNewPrivileges=true
ProtectSystem=strict
ProtectHome=true
ReadWritePaths=/opt/edubook/logs /opt/edubook/uploads
PrivateTmp=true

# Resource limits
LimitNOFILE=65536
MemoryMax=2G

[Install]
WantedBy=multi-user.target
```

### 6. Start Backend Service

```bash
# Reload systemd and start service
sudo systemctl daemon-reload
sudo systemctl enable edubook-backend
sudo systemctl start edubook-backend

# Check service status
sudo systemctl status edubook-backend

# View logs
sudo journalctl -u edubook-backend -f
```

---

## Frontend Deployment

### 1. Build Frontend

```bash
# Navigate to frontend directory
cd /opt/edubook/frontend

# Install dependencies
npm install --production

# Build for production
npm run build

# Copy build files to web server directory
sudo cp -r build/* /var/www/html/edubook/
sudo chown -R www-data:www-data /var/www/html/edubook/
```

### 2. Nginx Configuration

Create `/etc/nginx/sites-available/edubook`:
```nginx
# Rate limiting
limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;
limit_req_zone $binary_remote_addr zone=login:10m rate=5r/m;

# Upstream backend servers
upstream backend {
    server 127.0.0.1:8080 max_fails=3 fail_timeout=30s;
    # Add more servers for load balancing
    # server 127.0.0.1:8081 max_fails=3 fail_timeout=30s;
}

# HTTP server (redirects to HTTPS)
server {
    listen 80;
    server_name yourdomain.com www.yourdomain.com;
    return 301 https://$server_name$request_uri;
}

# HTTPS server
server {
    listen 443 ssl http2;
    server_name yourdomain.com www.yourdomain.com;

    # SSL Configuration
    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers ECDHE-RSA-AES256-GCM-SHA512:DHE-RSA-AES256-GCM-SHA512:ECDHE-RSA-AES256-GCM-SHA384;
    ssl_prefer_server_ciphers off;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;

    # Security Headers
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Referrer-Policy "no-referrer-when-downgrade" always;
    add_header Content-Security-Policy "default-src 'self' http: https: data: blob: 'unsafe-inline'" always;
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

    # Frontend files
    root /var/www/html/edubook;
    index index.html;

    # Gzip compression
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types
        text/plain
        text/css
        text/xml
        text/javascript
        application/javascript
        application/xml+rss
        application/json;

    # Static file caching
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # API proxy
    location /api/ {
        limit_req zone=api burst=20 nodelay;
        
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Timeouts
        proxy_connect_timeout 30s;
        proxy_send_timeout 30s;
        proxy_read_timeout 30s;
        
        # Buffer settings
        proxy_buffering on;
        proxy_buffer_size 4k;
        proxy_buffers 8 4k;
    }

    # Stricter rate limiting for authentication
    location /api/auth/login {
        limit_req zone=login burst=5 nodelay;
        
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # File uploads
    location /api/upload/ {
        client_max_body_size 10M;
        
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Frontend routing (SPA)
    location / {
        try_files $uri $uri/ /index.html;
    }

    # Health check
    location /health {
        access_log off;
        return 200 "healthy\n";
    }
}
```

### 3. Enable Site and Restart Nginx

```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/edubook /etc/nginx/sites-enabled/

# Test configuration
sudo nginx -t

# Restart Nginx
sudo systemctl restart nginx
```

---

## SSL Configuration

### Using Let's Encrypt (Recommended)

```bash
# Install Certbot
sudo apt install -y certbot python3-certbot-nginx

# Obtain SSL certificate
sudo certbot --nginx -d yourdomain.com -d www.yourdomain.com

# Test automatic renewal
sudo certbot renew --dry-run

# Set up automatic renewal
echo "0 12 * * * /usr/bin/certbot renew --quiet" | sudo crontab -
```

### Manual SSL Certificate

If using a commercial SSL certificate:

```bash
# Create SSL directory
sudo mkdir -p /etc/nginx/ssl

# Copy certificate files
sudo cp your-certificate.crt /etc/nginx/ssl/
sudo cp your-private-key.key /etc/nginx/ssl/
sudo cp ca-bundle.crt /etc/nginx/ssl/

# Set proper permissions
sudo chmod 600 /etc/nginx/ssl/your-private-key.key
sudo chmod 644 /etc/nginx/ssl/your-certificate.crt
```

Update Nginx configuration:
```nginx
ssl_certificate /etc/nginx/ssl/your-certificate.crt;
ssl_certificate_key /etc/nginx/ssl/your-private-key.key;
```

---

## Monitoring & Logging

### 1. Application Monitoring

#### Install Prometheus
```bash
# Create prometheus user
sudo useradd --no-create-home --shell /bin/false prometheus

# Create directories
sudo mkdir /etc/prometheus /var/lib/prometheus
sudo chown prometheus:prometheus /etc/prometheus /var/lib/prometheus

# Download and install Prometheus
wget https://github.com/prometheus/prometheus/releases/download/v2.40.0/prometheus-2.40.0.linux-amd64.tar.gz
tar xvf prometheus-2.40.0.linux-amd64.tar.gz
sudo cp prometheus-2.40.0.linux-amd64/prometheus /usr/local/bin/
sudo cp prometheus-2.40.0.linux-amd64/promtool /usr/local/bin/
sudo chown prometheus:prometheus /usr/local/bin/prometheus /usr/local/bin/promtool
```

#### Prometheus Configuration (/etc/prometheus/prometheus.yml)
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'edubook-backend'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/api/actuator/prometheus'
    
  - job_name: 'node-exporter'
    static_configs:
      - targets: ['localhost:9100']
      
  - job_name: 'nginx-exporter'
    static_configs:
      - targets: ['localhost:9113']
```

#### Grafana Setup
```bash
# Install Grafana
wget -q -O - https://packages.grafana.com/gpg.key | sudo apt-key add -
echo "deb https://packages.grafana.com/oss/deb stable main" | sudo tee /etc/apt/sources.list.d/grafana.list
sudo apt update && sudo apt install -y grafana

# Start and enable Grafana
sudo systemctl start grafana-server
sudo systemctl enable grafana-server
```

### 2. Log Management

#### Centralized Logging with ELK Stack

```bash
# Install Elasticsearch
wget -qO - https://artifacts.elastic.co/GPG-KEY-elasticsearch | sudo apt-key add -
echo "deb https://artifacts.elastic.co/packages/7.x/apt stable main" | sudo tee /etc/apt/sources.list.d/elastic-7.x.list
sudo apt update && sudo apt install -y elasticsearch

# Configure Elasticsearch (/etc/elasticsearch/elasticsearch.yml)
cluster.name: edubook-logs
node.name: node-1
network.host: localhost
http.port: 9200
discovery.type: single-node

# Start Elasticsearch
sudo systemctl start elasticsearch
sudo systemctl enable elasticsearch

# Install Logstash
sudo apt install -y logstash

# Install Kibana
sudo apt install -y kibana
```

#### Log Rotation
```bash
# Configure logrotate for application logs
sudo tee /etc/logrotate.d/edubook << EOF
/opt/edubook/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 0644 edubook edubook
    postrotate
        systemctl reload edubook-backend
    endscript
}
EOF
```

### 3. Health Checks and Alerting

#### System Health Check Script
```bash
#!/bin/bash
# /opt/edubook/scripts/health-check.sh

# Check backend service
if ! systemctl is-active --quiet edubook-backend; then
    echo "ALERT: Backend service is down"
    # Send alert (email, Slack, etc.)
fi

# Check database connection
if ! mysqladmin ping -h localhost -u edubook -p$DB_PASSWORD &>/dev/null; then
    echo "ALERT: Database connection failed"
fi

# Check disk space
DISK_USAGE=$(df / | awk 'NR==2 {print $5}' | sed 's/%//')
if [ $DISK_USAGE -gt 85 ]; then
    echo "ALERT: Disk usage is ${DISK_USAGE}%"
fi

# Check memory usage
MEM_USAGE=$(free | awk 'NR==2{printf "%.0f", $3*100/$2}')
if [ $MEM_USAGE -gt 85 ]; then
    echo "ALERT: Memory usage is ${MEM_USAGE}%"
fi
```

#### Cron Job for Health Checks
```bash
# Add to crontab (every 5 minutes)
*/5 * * * * /opt/edubook/scripts/health-check.sh >> /opt/edubook/logs/health-check.log 2>&1
```

---

## Backup Strategies

### 1. Database Backup

#### Automated MySQL Backup Script
```bash
#!/bin/bash
# /opt/edubook/scripts/backup-database.sh

BACKUP_DIR="/opt/edubook/backups/database"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="edubook_backup_${DATE}.sql"
DB_NAME="edubook"
DB_USER="edubook"
DB_PASS="$DB_PASSWORD"

# Create backup directory
mkdir -p $BACKUP_DIR

# Create backup
mysqldump -u $DB_USER -p$DB_PASS $DB_NAME > $BACKUP_DIR/$BACKUP_FILE

# Compress backup
gzip $BACKUP_DIR/$BACKUP_FILE

# Remove backups older than 30 days
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete

# Upload to cloud storage (optional)
# aws s3 cp $BACKUP_DIR/${BACKUP_FILE}.gz s3://your-backup-bucket/database/

echo "Database backup completed: ${BACKUP_FILE}.gz"
```

#### Schedule Database Backups
```bash
# Add to crontab (daily at 2 AM)
0 2 * * * /opt/edubook/scripts/backup-database.sh >> /opt/edubook/logs/backup.log 2>&1
```

### 2. File Backup

#### Application Files Backup
```bash
#!/bin/bash
# /opt/edubook/scripts/backup-files.sh

BACKUP_DIR="/opt/edubook/backups/files"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="edubook_files_${DATE}.tar.gz"

# Create backup directory
mkdir -p $BACKUP_DIR

# Create compressed archive of uploads
tar -czf $BACKUP_DIR/$BACKUP_FILE /opt/edubook/uploads/

# Remove backups older than 7 days
find $BACKUP_DIR -name "*.tar.gz" -mtime +7 -delete

echo "Files backup completed: $BACKUP_FILE"
```

### 3. Cloud Backup Integration

#### AWS S3 Backup
```bash
# Install AWS CLI
curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip" -o "awscliv2.zip"
unzip awscliv2.zip
sudo ./aws/install

# Configure AWS credentials
aws configure

# Sync backups to S3
aws s3 sync /opt/edubook/backups/ s3://your-backup-bucket/edubook/ --delete
```

#### Google Cloud Storage Backup
```bash
# Install Google Cloud SDK
curl https://sdk.cloud.google.com | bash
exec -l $SHELL
gcloud init

# Sync backups to GCS
gsutil -m rsync -r -d /opt/edubook/backups/ gs://your-backup-bucket/edubook/
```

---

## CI/CD Pipeline

### 1. GitHub Actions Workflow

Create `.github/workflows/deploy.yml`:
```yaml
name: Deploy to Production

on:
  push:
    branches: [main]
  workflow_dispatch:

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 11
        uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
          
      - name: Set up Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
          
      - name: Cache Maven dependencies
        uses: actions/cache@v3
        with:
          path: ~/.m2
          key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
          
      - name: Cache npm dependencies
        uses: actions/cache@v3
        with:
          path: ~/.npm
          key: ${{ runner.os }}-node-${{ hashFiles('**/package-lock.json') }}
          
      - name: Run backend tests
        run: |
          cd backend
          ./mvnw test
          
      - name: Run frontend tests
        run: |
          cd frontend
          npm ci
          npm test -- --coverage --watchAll=false

  build:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 11
        uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
          
      - name: Set up Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'
          
      - name: Build backend
        run: |
          cd backend
          ./mvnw clean package -DskipTests
          
      - name: Build frontend
        run: |
          cd frontend
          npm ci
          npm run build
          
      - name: Upload artifacts
        uses: actions/upload-artifact@v3
        with:
          name: build-artifacts
          path: |
            backend/target/*.jar
            frontend/build/

  deploy:
    needs: build
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    steps:
      - name: Download artifacts
        uses: actions/download-artifact@v3
        with:
          name: build-artifacts
          
      - name: Deploy to server
        uses: appleboy/ssh-action@v0.1.5
        with:
          host: ${{ secrets.HOST }}
          username: ${{ secrets.USERNAME }}
          key: ${{ secrets.SSH_KEY }}
          script: |
            # Stop services
            sudo systemctl stop edubook-backend
            
            # Backup current version
            cp /opt/edubook/backend/app.jar /opt/edubook/backup/app.jar.$(date +%Y%m%d_%H%M%S)
            
            # Deploy new version
            cp /tmp/backend/target/*.jar /opt/edubook/backend/app.jar
            cp -r /tmp/frontend/build/* /var/www/html/edubook/
            
            # Set permissions
            chown edubook:edubook /opt/edubook/backend/app.jar
            chown -R www-data:www-data /var/www/html/edubook/
            
            # Start services
            sudo systemctl start edubook-backend
            
            # Health check
            sleep 30
            curl -f http://localhost:8080/api/actuator/health || exit 1
            
      - name: Notify deployment
        uses: 8398a7/action-slack@v3
        with:
          status: ${{ job.status }}
          channel: '#deployments'
          webhook_url: ${{ secrets.SLACK_WEBHOOK }}
```

### 2. Jenkins Pipeline

Create `Jenkinsfile`:
```groovy
pipeline {
    agent any
    
    environment {
        JAVA_HOME = '/usr/lib/jvm/java-11-openjdk-amd64'
        NODE_VERSION = '18'
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Test') {
            parallel {
                stage('Backend Tests') {
                    steps {
                        dir('backend') {
                            sh './mvnw test'
                        }
                    }
                    post {
                        always {
                            publishTestResults testResultsPattern: 'backend/target/surefire-reports/**/*.xml'
                        }
                    }
                }
                
                stage('Frontend Tests') {
                    steps {
                        dir('frontend') {
                            sh '''
                                npm ci
                                npm test -- --coverage --watchAll=false
                            '''
                        }
                    }
                    post {
                        always {
                            publishHTML([
                                allowMissing: false,
                                alwaysLinkToLastBuild: true,
                                keepAll: true,
                                reportDir: 'frontend/coverage/lcov-report',
                                reportFiles: 'index.html',
                                reportName: 'Coverage Report'
                            ])
                        }
                    }
                }
            }
        }
        
        stage('Build') {
            parallel {
                stage('Build Backend') {
                    steps {
                        dir('backend') {
                            sh './mvnw clean package -DskipTests'
                        }
                    }
                }
                
                stage('Build Frontend') {
                    steps {
                        dir('frontend') {
                            sh '''
                                npm ci
                                npm run build
                            '''
                        }
                    }
                }
            }
        }
        
        stage('Deploy') {
            when {
                branch 'main'
            }
            steps {
                script {
                    def servers = ['prod-server-1', 'prod-server-2']
                    
                    servers.each { server ->
                        sshagent(['production-ssh-key']) {
                            sh """
                                scp backend/target/*.jar ${server}:/opt/edubook/backend/app-new.jar
                                scp -r frontend/build/* ${server}:/var/www/html/edubook-new/
                                
                                ssh ${server} '
                                    sudo systemctl stop edubook-backend
                                    mv /opt/edubook/backend/app.jar /opt/edubook/backend/app-backup.jar
                                    mv /opt/edubook/backend/app-new.jar /opt/edubook/backend/app.jar
                                    mv /var/www/html/edubook /var/www/html/edubook-backup
                                    mv /var/www/html/edubook-new /var/www/html/edubook
                                    sudo systemctl start edubook-backend
                                    
                                    # Health check
                                    sleep 30
                                    curl -f http://localhost:8080/api/actuator/health
                                '
                            """
                        }
                    }
                }
            }
        }
    }
    
    post {
        success {
            slackSend(
                channel: '#deployments',
                color: 'good',
                message: "✅ Deployment successful: ${env.JOB_NAME} - ${env.BUILD_NUMBER}"
            )
        }
        
        failure {
            slackSend(
                channel: '#deployments',
                color: 'danger',
                message: "❌ Deployment failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}"
            )
        }
    }
}
```

---

## Security Hardening

### 1. System Security

#### Firewall Configuration (UFW)
```bash
# Enable UFW
sudo ufw enable

# Default policies
sudo ufw default deny incoming
sudo ufw default allow outgoing

# Allow SSH (change port if needed)
sudo ufw allow 22/tcp

# Allow HTTP and HTTPS
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# Allow MySQL (local only)
sudo ufw allow from 127.0.0.1 to any port 3306

# Check status
sudo ufw status verbose
```

#### SSH Security
```bash
# Edit SSH configuration
sudo nano /etc/ssh/sshd_config

# Recommended settings:
Port 22                          # Change to non-standard port
PermitRootLogin no
PasswordAuthentication no
PubkeyAuthentication yes
MaxAuthTries 3
ClientAliveInterval 300
ClientAliveCountMax 2
AllowUsers edubook

# Restart SSH service
sudo systemctl restart sshd
```

#### Fail2Ban Configuration
```bash
# Install Fail2Ban
sudo apt install -y fail2ban

# Configure Fail2Ban (/etc/fail2ban/jail.local)
[DEFAULT]
bantime = 3600
findtime = 600
maxretry = 3

[sshd]
enabled = true
port = 22
logpath = /var/log/auth.log

[nginx-http-auth]
enabled = true
filter = nginx-http-auth
logpath = /var/log/nginx/error.log

[nginx-noscript]
enabled = true
port = http,https
filter = nginx-noscript
logpath = /var/log/nginx/access.log
maxretry = 6

# Start Fail2Ban
sudo systemctl start fail2ban
sudo systemctl enable fail2ban
```

### 2. Application Security

#### Environment Variables Security
```bash
# Secure environment file permissions
sudo chmod 600 /opt/edubook/backend/.env
sudo chown edubook:edubook /opt/edubook/backend/.env
```

#### Database Security
```sql
-- Remove anonymous users
DELETE FROM mysql.user WHERE User='';

-- Remove remote root login
DELETE FROM mysql.user WHERE User='root' AND Host NOT IN ('localhost', '127.0.0.1', '::1');

-- Remove test database
DROP DATABASE IF EXISTS test;
DELETE FROM mysql.db WHERE Db='test' OR Db='test\\_%';

-- Reload privileges
FLUSH PRIVILEGES;
```

#### File Permissions
```bash
# Set secure permissions for application files
find /opt/edubook -type f -exec chmod 644 {} \;
find /opt/edubook -type d -exec chmod 755 {} \;
chmod 600 /opt/edubook/backend/.env
chmod +x /opt/edubook/scripts/*.sh
```

### 3. Web Security

#### Security Headers (already in Nginx config)
- X-Frame-Options: Prevent clickjacking
- X-Content-Type-Options: Prevent MIME type sniffing
- X-XSS-Protection: XSS protection
- Content-Security-Policy: Control resource loading
- Strict-Transport-Security: Force HTTPS

#### Rate Limiting (configured in Nginx)
- API endpoints: 10 requests/second
- Authentication: 5 requests/minute
- Burst handling with delays

---

## Troubleshooting

### Common Issues

#### 1. Backend Service Won't Start
```bash
# Check service status
sudo systemctl status edubook-backend

# Check logs
sudo journalctl -u edubook-backend -f

# Common fixes:
# - Check Java installation
# - Verify database connection
# - Check file permissions
# - Validate configuration files
```

#### 2. Database Connection Issues
```bash
# Test MySQL connection
mysql -u edubook -p -h localhost edubook

# Check MySQL service
sudo systemctl status mysql

# Review MySQL logs
sudo tail -f /var/log/mysql/error.log

# Common fixes:
# - Verify credentials
# - Check firewall rules
# - Ensure MySQL is running
# - Validate connection string
```

#### 3. Frontend Not Loading
```bash
# Check Nginx status
sudo systemctl status nginx

# Test Nginx configuration
sudo nginx -t

# Check Nginx logs
sudo tail -f /var/log/nginx/error.log
sudo tail -f /var/log/nginx/access.log

# Common fixes:
# - Check file permissions
# - Verify build files exist
# - Test proxy configuration
# - Check SSL certificate
```

#### 4. SSL Certificate Issues
```bash
# Check certificate expiration
openssl x509 -in /etc/letsencrypt/live/yourdomain.com/fullchain.pem -text -noout | grep "Not After"

# Test SSL configuration
openssl s_client -connect yourdomain.com:443

# Renew Let's Encrypt certificate
sudo certbot renew

# Check certificate validation
curl -I https://yourdomain.com
```

#### 5. Performance Issues
```bash
# Check system resources
htop
free -h
df -h
iostat -x 1

# Check application metrics
curl http://localhost:8080/api/actuator/metrics

# Database performance
SHOW PROCESSLIST;
SHOW ENGINE INNODB STATUS;

# Nginx performance
curl -s http://localhost/nginx_status
```

### Monitoring Commands

#### System Monitoring
```bash
# Real-time system stats
htop
iotop
nethogs

# Disk usage
du -sh /opt/edubook/*
df -h

# Network connections
netstat -tulpn | grep :8080
ss -tulpn | grep :3306

# Process monitoring
ps aux | grep java
ps aux | grep nginx
```

#### Application Monitoring
```bash
# Backend health check
curl http://localhost:8080/api/actuator/health

# Database queries
mysql -u edubook -p edubook -e "SHOW PROCESSLIST;"

# Log monitoring
tail -f /opt/edubook/logs/application.log
tail -f /var/log/nginx/access.log
```

### Emergency Procedures

#### Rollback Deployment
```bash
#!/bin/bash
# Emergency rollback script

# Stop current service
sudo systemctl stop edubook-backend

# Restore previous version
if [ -f /opt/edubook/backup/app.jar.* ]; then
    LATEST_BACKUP=$(ls -t /opt/edubook/backup/app.jar.* | head -1)
    cp $LATEST_BACKUP /opt/edubook/backend/app.jar
    echo "Restored from: $LATEST_BACKUP"
fi

# Restore frontend
if [ -d /var/www/html/edubook-backup ]; then
    rm -rf /var/www/html/edubook
    mv /var/www/html/edubook-backup /var/www/html/edubook
    echo "Frontend restored from backup"
fi

# Start service
sudo systemctl start edubook-backend

# Health check
sleep 30
curl -f http://localhost:8080/api/actuator/health && echo "Rollback successful" || echo "Rollback failed"
```

#### Database Recovery
```bash
#!/bin/bash
# Database recovery script

BACKUP_FILE="/opt/edubook/backups/database/edubook_backup_latest.sql.gz"

if [ -f "$BACKUP_FILE" ]; then
    echo "Restoring database from: $BACKUP_FILE"
    
    # Stop application
    sudo systemctl stop edubook-backend
    
    # Restore database
    gunzip < $BACKUP_FILE | mysql -u edubook -p edubook
    
    # Start application
    sudo systemctl start edubook-backend
    
    echo "Database recovery completed"
else
    echo "No backup file found: $BACKUP_FILE"
fi
```

---

This comprehensive deployment guide covers all aspects of deploying EduBook to production environments. For additional support or specific deployment scenarios, please refer to the other documentation files or contact the development team.