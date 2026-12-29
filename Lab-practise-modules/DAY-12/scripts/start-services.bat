@echo off
cd /d "%~dp0.."
start "Discovery Server" cmd /k "cd /d discovery-server && mvn spring-boot:run"
timeout /t 15 /nobreak >nul
start "Student Service" cmd /k "cd /d student-service && mvn spring-boot:run"
start "Course Service" cmd /k "cd /d course-service && mvn spring-boot:run"
timeout /t 10 /nobreak >nul
start "Enrollment Service" cmd /k "cd /d enrollment-service && mvn spring-boot:run"
timeout /t 10 /nobreak >nul
start "API Gateway" cmd /k "cd /d api-gateway && mvn spring-boot:run"
