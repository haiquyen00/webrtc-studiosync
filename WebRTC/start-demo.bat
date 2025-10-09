@echo off
echo Starting WebRTC StudioSync Demo...
echo.

cd /d "C:\Users\HELLO\Desktop\WebRTC\WebRTC"

echo Building application...
call mvnw.cmd clean package -DskipTests

echo.
echo Starting Spring Boot application with demo profile...
echo Server will be available at: http://localhost:8080
echo.

call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo

pause