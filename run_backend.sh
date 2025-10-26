#!/bin/bash

echo "Starting AI Assistant Backend..."
echo

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed or not in PATH"
    echo "Please install Maven 3.6 or higher"
    exit 1
fi

# Navigate to backend directory
cd backend

# Check if pom.xml exists
if [ ! -f "pom.xml" ]; then
    echo "Error: pom.xml not found in backend directory"
    echo "Please ensure you're in the correct directory"
    exit 1
fi

echo "Installing dependencies..."
mvn clean install -q

if [ $? -ne 0 ]; then
    echo "Error: Failed to install dependencies"
    exit 1
fi

echo
echo "Starting Spring Boot application..."
echo "Backend will be available at: http://localhost:8080/api"
echo "Press Ctrl+C to stop the server"
echo

mvn spring-boot:run

