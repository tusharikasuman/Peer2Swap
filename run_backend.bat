@echo off
echo Starting AI Assistant Backend...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)

REM Navigate to backend directory
cd backend

REM Check if pom.xml exists
if not exist pom.xml (
    echo Error: pom.xml not found in backend directory
    echo Please ensure you're in the correct directory
    pause
    exit /b 1
)

echo Installing dependencies...
call mvn clean install -q

if %errorlevel% neq 0 (
    echo Error: Failed to install dependencies
    pause
    exit /b 1
)

echo.
echo Starting Spring Boot application...
echo Backend will be available at: http://localhost:8080/api
echo Press Ctrl+C to stop the server
echo.

call mvn spring-boot:run

pause
