package com.aiassistant.controller;

import com.aiassistant.model.ChatMessage;
import com.aiassistant.model.User;
import com.aiassistant.service.ChatService;
import com.aiassistant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for chat endpoints
 * 
 * Handles chat message processing and history retrieval
 */
@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Process a chat message and get AI response
     * 
     * @param request the chat request containing user ID and message
     * @return response with AI response and message details
     */
    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> askQuestion(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String userMessage = request.get("message").toString();
            
            // Validate input
            if (userMessage == null || userMessage.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Message is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Process message and get AI response
            ChatMessage chatMessage = chatService.processMessage(user, userMessage.trim());
            
            response.put("success", true);
            response.put("message", "Message processed successfully");
            response.put("chatMessage", Map.of(
                "id", chatMessage.getId(),
                "userMessage", chatMessage.getUserMessage(),
                "aiResponse", chatMessage.getAiResponse(),
                "timestamp", chatMessage.getTimestamp()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "Invalid user ID format");
            return ResponseEntity.badRequest().body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to process message: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get chat history for a user
     * 
     * @param userId the user ID
     * @return response with chat history
     */
    @GetMapping("/history/{userId}")
    public ResponseEntity<Map<String, Object>> getChatHistory(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get chat history
            List<ChatMessage> chatHistory = chatService.getChatHistory(user);
            
            response.put("success", true);
            response.put("message", "Chat history retrieved successfully");
            response.put("chatHistory", chatHistory.stream().map(chatMessage -> Map.of(
                "id", chatMessage.getId(),
                "userMessage", chatMessage.getUserMessage(),
                "aiResponse", chatMessage.getAiResponse(),
                "timestamp", chatMessage.getTimestamp()
            )).toList());
            response.put("totalMessages", chatHistory.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve chat history: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Clear chat history for a user
     * 
     * @param userId the user ID
     * @return response confirming history cleared
     */
    @DeleteMapping("/history/{userId}")
    public ResponseEntity<Map<String, Object>> clearChatHistory(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Clear chat history
            chatService.clearChatHistory(user);
            
            response.put("success", true);
            response.put("message", "Chat history cleared successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to clear chat history: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
