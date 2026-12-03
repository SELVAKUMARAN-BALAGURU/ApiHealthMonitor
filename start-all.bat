@echo off
echo ========================================================
echo Launching API Sentinel Full Stack Platform
echo ========================================================
echo.
echo 1. Starting Spring Boot Backend in separate window...
start "API Sentinel Backend (Port 8080)" cmd /k "%~dp0start-backend.bat"

echo 2. Starting React Vite Frontend in separate window...
start "API Sentinel Frontend (Port 3000)" cmd /k "%~dp0start-frontend.bat"

echo.
echo ========================================================
echo API Sentinel is starting!
echo Backend API & Swagger: http://localhost:8080/swagger-ui.html
echo Frontend Dashboard:   http://localhost:3000
echo ========================================================
echo.
pause
