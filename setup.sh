#!/bin/bash

# EduBook Project Setup Script
echo "🚀 Setting up EduBook - React + Spring Boot Application"
echo "=================================================="

# Check prerequisites
echo "✅ Checking prerequisites..."

# Check Node.js
if ! command -v node &> /dev/null; then
    echo "❌ Node.js is not installed. Please install Node.js 16+ from https://nodejs.org/"
    exit 1
fi

# Check npm
if ! command -v npm &> /dev/null; then
    echo "❌ npm is not installed. Please install npm."
    exit 1
fi

# Check Java
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17+ from https://adoptium.net/"
    exit 1
fi

# Check Maven
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven from https://maven.apache.org/"
    exit 1
fi

echo "✅ All prerequisites are installed!"

# Setup Frontend
echo ""
echo "📦 Setting up React Frontend..."
cd edubook-react

if [ ! -f "package.json" ]; then
    echo "❌ package.json not found in edubook-react directory"
    exit 1
fi

echo "Installing React dependencies..."
npm install

if [ $? -eq 0 ]; then
    echo "✅ React dependencies installed successfully!"
else
    echo "❌ Failed to install React dependencies"
    exit 1
fi

cd ..

# Setup Backend
echo ""
echo "☕ Setting up Spring Boot Backend..."
cd edubook-backend

if [ ! -f "pom.xml" ]; then
    echo "❌ pom.xml not found in edubook-backend directory"
    exit 1
fi

echo "Installing Spring Boot dependencies..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Spring Boot dependencies installed successfully!"
else
    echo "❌ Failed to install Spring Boot dependencies"
    exit 1
fi

cd ..

# Create environment files
echo ""
echo "⚙️  Creating environment configuration files..."

# Frontend .env
cat > edubook-react/.env << EOL
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_ENV=development
GENERATE_SOURCEMAP=false
EOL

# Backend application-dev.properties
cat > edubook-backend/src/main/resources/application-dev.properties << EOL
# Development Environment Configuration
server.port=8080
server.servlet.context-path=/api

# H2 Database for Development
spring.datasource.url=jdbc:h2:mem:edubook_dev
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JWT Configuration
edubook.jwt.secret=EduBookSecretKeyForDevelopment2025VeryLongAndSecureKey
edubook.jwt.expiration=86400000
edubook.jwt.refresh-expiration=604800000

# CORS Configuration
edubook.cors.allowed-origins=http://localhost:3000,http://localhost:3001
edubook.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
edubook.cors.allowed-headers=*
edubook.cors.allow-credentials=true

# Logging
logging.level.com.edubook=DEBUG
logging.level.org.springframework.security=INFO
logging.level.org.springframework.web=INFO

# API Documentation
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.enabled=true
EOL

# Create startup scripts
echo ""
echo "📝 Creating startup scripts..."

# Frontend startup script
cat > start-frontend.sh << 'EOL'
#!/bin/bash
echo "🚀 Starting React Frontend on http://localhost:3000"
cd edubook-react
npm start
EOL

# Backend startup script
cat > start-backend.sh << 'EOL'
#!/bin/bash
echo "☕ Starting Spring Boot Backend on http://localhost:8080"
cd edubook-backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
EOL

# Full application startup script
cat > start-application.sh << 'EOL'
#!/bin/bash
echo "🚀 Starting EduBook Full Stack Application"
echo "=========================================="

# Start backend in background
echo "Starting Spring Boot Backend..."
cd edubook-backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev &
BACKEND_PID=$!

# Wait for backend to start
echo "Waiting for backend to start..."
sleep 30

# Start frontend
echo "Starting React Frontend..."
cd ../edubook-react
npm start &
FRONTEND_PID=$!

echo ""
echo "✅ Application started successfully!"
echo "📱 Frontend: http://localhost:3000"
echo "🔧 Backend API: http://localhost:8080/api"
echo "🗄️  Database Console: http://localhost:8080/api/h2-console"
echo "📚 API Documentation: http://localhost:8080/swagger-ui.html"
echo ""
echo "Press Ctrl+C to stop all services"

# Wait for user interrupt
trap 'kill $BACKEND_PID $FRONTEND_PID; exit' INT
wait
EOL

# Make scripts executable
chmod +x start-frontend.sh
chmod +x start-backend.sh
chmod +x start-application.sh

# Create Docker setup
echo ""
echo "🐳 Creating Docker configuration..."

# Docker Compose
cat > docker-compose.yml << EOL
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: edubook-postgres
    environment:
      POSTGRES_DB: edubook
      POSTGRES_USER: edubook
      POSTGRES_PASSWORD: edubook123
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - edubook-network

  backend:
    build:
      context: ./edubook-backend
      dockerfile: Dockerfile
    container_name: edubook-backend
    environment:
      SPRING_PROFILES_ACTIVE: docker
      DB_HOST: postgres
      DB_PORT: 5432
      DB_NAME: edubook
      DB_USER: edubook
      DB_PASSWORD: edubook123
    ports:
      - "8080:8080"
    depends_on:
      - postgres
    networks:
      - edubook-network

  frontend:
    build:
      context: ./edubook-react
      dockerfile: Dockerfile
    container_name: edubook-frontend
    environment:
      REACT_APP_API_URL: http://localhost:8080/api
    ports:
      - "3000:80"
    depends_on:
      - backend
    networks:
      - edubook-network

volumes:
  postgres_data:

networks:
  edubook-network:
    driver: bridge
EOL

# Backend Dockerfile
cat > edubook-backend/Dockerfile << EOL
FROM openjdk:17-jdk-alpine

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN apk add --no-cache maven
RUN mvn clean package -DskipTests

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "target/edubook-backend-0.0.1-SNAPSHOT.jar"]
EOL

# Frontend Dockerfile
cat > edubook-react/Dockerfile << EOL
# Build stage
FROM node:16-alpine as build

WORKDIR /app

COPY package*.json ./
RUN npm ci --only=production

COPY . .
RUN npm run build

# Production stage
FROM nginx:alpine

COPY --from=build /app/build /usr/share/nginx/html

# Custom nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
EOL

# Nginx configuration for React
cat > edubook-react/nginx.conf << EOL
server {
    listen 80;
    server_name localhost;
    
    location / {
        root /usr/share/nginx/html;
        index index.html index.htm;
        try_files \$uri \$uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://backend:8080/api;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
}
EOL

echo ""
echo "🎉 Setup completed successfully!"
echo "================================"
echo ""
echo "📋 Quick Start Options:"
echo ""
echo "1️⃣  Development Mode (Recommended for development):"
echo "   ./start-application.sh"
echo ""
echo "2️⃣  Individual Services:"
echo "   Backend:  ./start-backend.sh"
echo "   Frontend: ./start-frontend.sh"
echo ""
echo "3️⃣  Docker Mode (Production-like):"
echo "   docker-compose up --build"
echo ""
echo "📱 Application URLs:"
echo "   Frontend: http://localhost:3000"
echo "   Backend API: http://localhost:8080/api"
echo "   Database Console: http://localhost:8080/api/h2-console"
echo "   API Documentation: http://localhost:8080/swagger-ui.html"
echo ""
echo "📚 Default Login Credentials (will be created on first run):"
echo "   Email: admin@edubook.com"
echo "   Password: admin123"
echo ""
echo "🔧 Configuration Files Created:"
echo "   - edubook-react/.env (Frontend environment)"
echo "   - edubook-backend/src/main/resources/application-dev.properties"
echo "   - docker-compose.yml (Docker deployment)"
echo "   - Dockerfile for both frontend and backend"
echo ""
echo "📖 Next Steps:"
echo "   1. Run './start-application.sh' to start both services"
echo "   2. Open http://localhost:3000 in your browser"
echo "   3. Register a new account or use default admin credentials"
echo "   4. Start exploring the application!"
echo ""
echo "Happy coding! 🚀"