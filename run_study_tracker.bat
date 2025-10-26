@echo off
echo Starting Study Progress Tracker...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

echo Compiling Study Progress Tracker...
javac -cp . *.java

if %errorlevel% neq 0 (
    echo Error: Compilation failed
    pause
    exit /b 1
)

echo.
echo Starting Study Progress Tracker...
echo.
echo Features:
echo - Dark theme sidebar navigation
echo - Notes with rich text editing
echo - Task list with progress tracking
echo - Study progress charts
echo - Daily journal entries
echo - Local chat room
echo - Customizable settings
echo.

java StudyProgressTracker

pause

