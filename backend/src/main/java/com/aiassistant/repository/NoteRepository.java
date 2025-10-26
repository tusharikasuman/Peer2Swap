package com.aiassistant.repository;

import com.aiassistant.model.Note;
import com.aiassistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for Note entity
 * 
 * Provides CRUD operations and custom query methods for Note management
 */
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    
    /**
     * Find all notes for a specific user
     * 
     * @param user the user to find notes for
     * @return list of notes ordered by creation date (newest first)
     */
    List<Note> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * Find all notes for a specific user by user ID
     * 
     * @param userId the ID of the user
     * @return list of notes ordered by creation date (newest first)
     */
    @Query("SELECT n FROM Note n WHERE n.user.id = :userId ORDER BY n.createdAt DESC")
    List<Note> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * Find notes by title containing the given text
     * 
     * @param user the user
     * @param title the title text to search for
     * @return list of matching notes
     */
    List<Note> findByUserAndTitleContainingIgnoreCase(User user, String title);
    
    /**
     * Count total notes for a user
     * 
     * @param user the user to count notes for
     * @return number of notes
     */
    long countByUser(User user);
    
    /**
     * Delete all notes for a user
     * 
     * @param user the user to delete notes for
     */
    void deleteByUser(User user);
}
