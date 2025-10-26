@echo off
echo 🚀 Setting up EduBook - React + Spring Boot Application
echo ==================================================

REM Check prerequisites
echo ✅ Checking prerequisites...

REM Check Node.js
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Node.js is not installed. Please install Node.js 16+ from https://nodejs.org/
    pause
    exit /b 1
)

REM Check npm
npm --version >nul 2>&1
if errorlevel 1 (
    echo ❌ npm is not installed. Please install npm.
    pause
    exit /b 1
)

REM Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ Java is not installed. Please install Java 17+ from https://adoptium.net/
    pause
    exit /b 1
)

REM Check Maven
mvn --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Maven is not installed. Please install Maven from https://maven.apache.org/
    pause
    exit /b 1
)

echo ✅ All prerequisites are installed!

REM Setup Frontend
echo.
echo 📦 Setting up React Frontend...
cd edubook-react

if not exist "package.json" (
    echo ❌ package.json not found in edubook-react directory
    pause
    exit /b 1
)

echo Installing React dependencies...
call npm install

if errorlevel 1 (
    echo ❌ Failed to install React dependencies
    pause
    exit /b 1
) else (
    echo ✅ React dependencies installed successfully!
)

cd ..

REM Setup Backend
echo.
echo ☕ Setting up Spring Boot Backend...
cd edubook-backend

if not exist "pom.xml" (
    echo ❌ pom.xml not found in edubook-backend directory
    pause
    exit /b 1
)

echo Installing Spring Boot dependencies...
call mvn clean install -DskipTests

if errorlevel 1 (
    echo ❌ Failed to install Spring Boot dependencies
    pause
    exit /b 1
) else (
    echo ✅ Spring Boot dependencies installed successfully!
)

cd ..

REM Create environment files
echo.
echo ⚙️ Creating environment configuration files...

REM Frontend .env
(
echo REACT_APP_API_URL=http://localhost:8080/api
echo REACT_APP_ENV=development
echo GENERATE_SOURCEMAP=false
) > edubook-react\.env

REM Backend application-dev.properties
(
echo # Development Environment Configuration
echo server.port=8080
echo server.servlet.context-path=/api
echo.
echo # H2 Database for Development
echo spring.datasource.url=jdbc:h2:mem:edubook_dev
echo spring.datasource.driverClassName=org.h2.Driver
echo spring.datasource.username=sa
echo spring.datasource.password=
echo.
echo # JPA Configuration
echo spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
echo spring.jpa.hibernate.ddl-auto=create-drop
echo spring.jpa.show-sql=true
echo spring.jpa.properties.hibernate.format_sql=true
echo.
echo # H2 Console
echo spring.h2.console.enabled=true
echo spring.h2.console.path=/h2-console
echo.
echo # JWT Configuration
echo edubook.jwt.secret=EduBookSecretKeyForDevelopment2025VeryLongAndSecureKey
echo edubook.jwt.expiration=86400000
echo edubook.jwt.refresh-expiration=604800000
echo.
echo # CORS Configuration
echo edubook.cors.allowed-origins=http://localhost:3000,http://localhost:3001
echo edubook.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
echo edubook.cors.allowed-headers=*
echo edubook.cors.allow-credentials=true
echo.
echo # Logging
echo logging.level.com.edubook=DEBUG
echo logging.level.org.springframework.security=INFO
echo logging.level.org.springframework.web=INFO
echo.
echo # API Documentation
echo springdoc.api-docs.path=/api-docs
echo springdoc.swagger-ui.path=/swagger-ui.html
echo springdoc.swagger-ui.enabled=true
) > edubook-backend\src\main\resources\application-dev.properties

REM Create startup scripts
echo.
echo 📝 Creating startup scripts...

REM Frontend startup script
(
echo @echo off
echo 🚀 Starting React Frontend on http://localhost:3000
echo cd edubook-react
echo npm start
echo pause
) > start-frontend.bat

REM Backend startup script
(
echo @echo off
echo ☕ Starting Spring Boot Backend on http://localhost:8080
echo cd edubook-backend
echo mvn spring-boot:run -Dspring-boot.run.profiles=dev
echo pause
) > start-backend.bat

REM Full application startup script
(
echo @echo off
echo 🚀 Starting EduBook Full Stack Application
echo ==========================================
echo.
echo Starting Spring Boot Backend...
echo start /b "Backend" cmd /c "cd edubook-backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev"
echo.
echo Waiting for backend to start...
echo timeout /t 30 /nobreak >nul
echo.
echo Starting React Frontend...
echo start "Frontend" cmd /c "cd edubook-react && npm start"
echo.
echo ✅ Application started successfully!
echo 📱 Frontend: http://localhost:3000
echo 🔧 Backend API: http://localhost:8080/api
echo 🗄️ Database Console: http://localhost:8080/api/h2-console
echo 📚 API Documentation: http://localhost:8080/swagger-ui.html
echo.
echo Press any key to exit...
echo pause >nul
) > start-application.bat

echo.
echo 🎉 Setup completed successfully!
echo ================================
echo.
echo 📋 Quick Start Options:
echo.
echo 1️⃣ Development Mode (Recommended for development):
echo    start-application.bat
echo.
echo 2️⃣ Individual Services:
echo    Backend:  start-backend.bat
echo    Frontend: start-frontend.bat
echo.
echo 📱 Application URLs:
echo    Frontend: http://localhost:3000
echo    Backend API: http://localhost:8080/api
echo    Database Console: http://localhost:8080/api/h2-console
echo    API Documentation: http://localhost:8080/swagger-ui.html
echo.
echo 📚 Default Login Credentials (will be created on first run):
echo    Email: admin@edubook.com
echo    Password: admin123
echo.
echo 🔧 Configuration Files Created:
echo    - edubook-react\.env (Frontend environment)
echo    - edubook-backend\src\main\resources\application-dev.properties
echo    - start-application.bat, start-frontend.bat, start-backend.bat
echo.
echo 📖 Next Steps:
echo    1. Run 'start-application.bat' to start both services
echo    2. Open http://localhost:3000 in your browser
echo    3. Register a new account or use default admin credentials
echo    4. Start exploring the application!
echo.
echo Happy coding! 🚀
pause