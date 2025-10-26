package com.aiassistant.service;

import org.springframework.stereotype.Service;
import java.util.Random;

/**
 * AI Service for generating responses
 * 
 * This service can be extended to integrate with OpenAI API or other AI services
 * Currently provides mock AI responses for demonstration
 */
@Service
public class AiService {
    
    private final Random random = new Random();
    
    // Mock AI responses for demonstration
    private final String[] greetings = {
        "Hello! How can I help you today?",
        "Hi there! What would you like to know?",
        "Greetings! I'm here to assist you with your questions.",
        "Hello! I'm your AI learning assistant. How can I help?"
    };
    
    private final String[] learningResponses = {
        "That's a great question! Let me help you understand that concept.",
        "I'd be happy to explain that topic to you.",
        "That's an interesting question. Here's what I can tell you about it.",
        "Let me break that down for you in simple terms."
    };
    
    private final String[] programmingResponses = {
        "Programming is a powerful skill that allows you to create software solutions.",
        "There are many programming languages, each with its own strengths and use cases.",
        "The key to learning programming is practice and building projects.",
        "Start with the basics and gradually work your way up to more complex concepts."
    };
    
    private final String[] generalResponses = {
        "I understand you're asking about that topic. Let me provide some insights.",
        "That's a thoughtful question. Here's my perspective on it.",
        "I can help you explore that concept further.",
        "Let me share some information that might be helpful."
    };
    
    /**
     * Get AI response for a user message
     * 
     * @param userMessage the user's input message
     * @return AI-generated response
     */
    public String getAiResponse(String userMessage) {
        String message = userMessage.toLowerCase().trim();
        
        // Handle greetings
        if (message.contains("hello") || message.contains("hi") || message.contains("hey")) {
            return greetings[random.nextInt(greetings.length)];
        }
        
        // Handle learning-related questions
        if (message.contains("learn") || message.contains("study") || message.contains("education")) {
            return learningResponses[random.nextInt(learningResponses.length)] + 
                   " Learning is a continuous process, and I'm here to support your educational journey.";
        }
        
        // Handle programming questions
        if (message.contains("programming") || message.contains("code") || message.contains("java") || 
            message.contains("python") || message.contains("javascript")) {
            return programmingResponses[random.nextInt(programmingResponses.length)] + 
                   " Would you like me to explain any specific programming concept in more detail?";
        }
        
        // Handle AI/technology questions
        if (message.contains("ai") || message.contains("artificial intelligence") || message.contains("machine learning")) {
            return "Artificial Intelligence is a fascinating field that involves creating systems that can perform tasks " +
                   "that typically require human intelligence. Machine learning is a subset of AI that focuses on " +
                   "algorithms that can learn from data. What specific aspect of AI interests you most?";
        }
        
        // Handle database questions
        if (message.contains("database") || message.contains("mysql") || message.contains("sql")) {
            return "Databases are essential for storing and managing data efficiently. MySQL is a popular " +
                   "relational database management system that uses SQL (Structured Query Language) for data " +
                   "manipulation. Are you working on a specific database project?";
        }
        
        // Handle Spring Boot questions
        if (message.contains("spring") || message.contains("spring boot")) {
            return "Spring Boot is a powerful Java framework that simplifies the development of " +
                   "production-ready applications. It provides auto-configuration, embedded servers, " +
                   "and many other features that make Java development more efficient. What would you " +
                   "like to know about Spring Boot specifically?";
        }
        
        // Default response
        return generalResponses[random.nextInt(generalResponses.length)] + 
               " Feel free to ask me about programming, learning, technology, or any other topic you're curious about!";
    }
    
    /**
     * Get a welcome message for new users
     * 
     * @return welcome message
     */
    public String getWelcomeMessage() {
        return "Welcome to the AI Learning Assistant! I'm here to help you with your questions about " +
               "programming, technology, learning, and more. Feel free to ask me anything!";
    }
}
