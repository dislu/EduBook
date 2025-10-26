@echo off
echo ☕ Starting Spring Boot Backend on http://localhost:8080
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
pause