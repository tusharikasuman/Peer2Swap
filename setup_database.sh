#!/bin/bash

echo "Setting up AI Assistant Database..."
echo

# Check if MySQL is available
if ! command -v mysql &> /dev/null; then
    echo "Error: MySQL is not installed or not in PATH"
    echo "Please install MySQL 8.0 or higher"
    exit 1
fi

# Check if schema.sql exists
if [ ! -f "database/schema.sql" ]; then
    echo "Error: schema.sql not found in database directory"
    echo "Please ensure you're in the correct directory"
    exit 1
fi

echo "Creating database and tables..."
echo "Please enter your MySQL root password when prompted"
echo

mysql -u root -p < database/schema.sql

if [ $? -ne 0 ]; then
    echo "Error: Failed to create database"
    echo "Please check your MySQL credentials and try again"
    exit 1
fi

echo
echo "Database setup completed successfully!"
echo
echo "Database: ai_assistant"
echo "Tables created: users, chat_message"
echo "Sample data inserted for testing"
echo
echo "You can now start the backend and frontend applications"
echo
