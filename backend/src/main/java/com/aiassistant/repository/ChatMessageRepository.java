package com.aiassistant.repository;

import com.aiassistant.model.ChatMessage;
import com.aiassistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for ChatMessage entity
 * 
 * Provides CRUD operations and custom query methods for chat message management
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    /**
     * Find all chat messages for a specific user
     * 
     * @param user the user to find messages for
     * @return list of chat messages ordered by timestamp
     */
    List<ChatMessage> findByUserOrderByTimestampAsc(User user);
    
    /**
     * Find all chat messages for a specific user by user ID
     * 
     * @param userId the ID of the user
     * @return list of chat messages ordered by timestamp
     */
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.user.id = :userId ORDER BY cm.timestamp ASC")
    List<ChatMessage> findByUserIdOrderByTimestampAsc(@Param("userId") Long userId);
    
    /**
     * Count total messages for a user
     * 
     * @param user the user to count messages for
     * @return number of messages
     */
    long countByUser(User user);
    
    /**
     * Find recent messages for a user (last N messages)
     * 
     * @param user the user
     * @param limit maximum number of messages to return
     * @return list of recent chat messages
     */
    @Query("SELECT cm FROM ChatMessage cm WHERE cm.user = :user ORDER BY cm.timestamp DESC")
    List<ChatMessage> findRecentMessagesByUser(@Param("user") User user, org.springframework.data.domain.Pageable pageable);
}
