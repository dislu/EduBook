@echo off
echo 🚀 Starting EduBook Full Stack Application
echo ==========================================
echo.
echo Starting Spring Boot Backend...
start "EduBook Backend" cmd /c "cd /d %~dp0edubook-backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev"
echo.
echo Waiting for backend to start...
timeout /t 30 /nobreak >nul
echo.
echo Starting React Frontend...
start "EduBook Frontend" cmd /c "cd /d %~dp0edubook-react && npm start"
echo.
echo ✅ Application started successfully!
echo 📱 Frontend: http://localhost:3000
echo 🔧 Backend API: http://localhost:8080/api
echo 🗄️ Database Console: http://localhost:8080/api/h2-console
echo 📚 API Documentation: http://localhost:8080/swagger-ui.html
echo.
echo Press any key to exit...
pause >nul