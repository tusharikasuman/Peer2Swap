package com.aiassistant.service;

import com.aiassistant.model.ChatMessage;
import com.aiassistant.model.User;
import com.aiassistant.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service class for Chat management
 * 
 * Handles business logic for chat operations including message processing and history
 */
@Service
public class ChatService {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @Autowired
    private AiService aiService;
    
    /**
     * Process a user message and get AI response
     * 
     * @param user the user sending the message
     * @param userMessage the user's message
     * @return the chat message with AI response
     */
    public ChatMessage processMessage(User user, String userMessage) {
        // Get AI response
        String aiResponse = aiService.getAiResponse(userMessage);
        
        // Create and save chat message
        ChatMessage chatMessage = new ChatMessage(user, userMessage, aiResponse);
        return chatMessageRepository.save(chatMessage);
    }
    
    /**
     * Get chat history for a user
     * 
     * @param user the user to get history for
     * @return list of chat messages ordered by timestamp
     */
    public List<ChatMessage> getChatHistory(User user) {
        return chatMessageRepository.findByUserOrderByTimestampAsc(user);
    }
    
    /**
     * Get chat history for a user by user ID
     * 
     * @param userId the ID of the user
     * @return list of chat messages ordered by timestamp
     */
    public List<ChatMessage> getChatHistoryByUserId(Long userId) {
        return chatMessageRepository.findByUserIdOrderByTimestampAsc(userId);
    }
    
    /**
     * Get total message count for a user
     * 
     * @param user the user
     * @return number of messages
     */
    public long getMessageCount(User user) {
        return chatMessageRepository.countByUser(user);
    }
    
    /**
     * Clear chat history for a user
     * 
     * @param user the user to clear history for
     */
    public void clearChatHistory(User user) {
        List<ChatMessage> messages = chatMessageRepository.findByUserOrderByTimestampAsc(user);
        chatMessageRepository.deleteAll(messages);
    }
}
