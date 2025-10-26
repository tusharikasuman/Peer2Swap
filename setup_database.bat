@echo off
echo Setting up AI Assistant Database...
echo.

REM Check if MySQL is available
mysql --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: MySQL is not installed or not in PATH
    echo Please install MySQL 8.0 or higher
    pause
    exit /b 1
)

REM Check if schema.sql exists
if not exist database\schema.sql (
    echo Error: schema.sql not found in database directory
    echo Please ensure you're in the correct directory
    pause
    exit /b 1
)

echo Creating database and tables...
echo Please enter your MySQL root password when prompted
echo.

mysql -u root -p < database\schema.sql

if %errorlevel% neq 0 (
    echo Error: Failed to create database
    echo Please check your MySQL credentials and try again
    pause
    exit /b 1
)

echo.
echo Database setup completed successfully!
echo.
echo Database: ai_assistant
echo Tables created: users, chat_message
echo Sample data inserted for testing
echo.
echo You can now start the backend and frontend applications
echo.

pause
