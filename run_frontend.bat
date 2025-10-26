@echo off
echo Starting AI Assistant Frontend...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

REM Navigate to frontend directory
cd frontend

REM Check if AIAssistantGUI.java exists
if not exist AIAssistantGUI.java (
    echo Error: AIAssistantGUI.java not found in frontend directory
    echo Please ensure you're in the correct directory
    pause
    exit /b 1
)

echo Compiling Java Swing application...
javac AIAssistantGUI.java

if %errorlevel% neq 0 (
    echo Error: Failed to compile the application
    echo Please check for compilation errors
    pause
    exit /b 1
)

echo.
echo Starting GUI application...
echo Make sure the backend is running on http://localhost:8080/api
echo.

java AIAssistantGUI

pause
