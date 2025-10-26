package com.aiassistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * Main Spring Boot Application class for AI Assistant Backend
 * 
 * This application provides REST APIs for:
 * - User authentication (register/login)
 * - Chat functionality with AI
 * - Chat history management
 */
@SpringBootApplication
@CrossOrigin(origins = "*")
public class AiAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiAssistantApplication.class, args);
        System.out.println("AI Assistant Backend is running on http://localhost:8080/api");
    }
}
