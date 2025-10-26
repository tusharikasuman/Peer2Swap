#!/bin/bash

echo "Starting AI Assistant Frontend..."
echo

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

# Navigate to frontend directory
cd frontend

# Check if AIAssistantGUI.java exists
if [ ! -f "AIAssistantGUI.java" ]; then
    echo "Error: AIAssistantGUI.java not found in frontend directory"
    echo "Please ensure you're in the correct directory"
    exit 1
fi

echo "Compiling Java Swing application..."
javac AIAssistantGUI.java

if [ $? -ne 0 ]; then
    echo "Error: Failed to compile the application"
    echo "Please check for compilation errors"
    exit 1
fi

echo
echo "Starting GUI application..."
echo "Make sure the backend is running on http://localhost:8080/api"
echo

java AIAssistantGUI
