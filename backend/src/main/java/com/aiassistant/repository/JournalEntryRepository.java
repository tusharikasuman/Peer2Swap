package com.aiassistant.repository;

import com.aiassistant.model.JournalEntry;
import com.aiassistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for JournalEntry entity
 * 
 * Provides CRUD operations and custom query methods for JournalEntry management
 */
@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
    
    /**
     * Find all journal entries for a specific user
     * 
     * @param user the user to find entries for
     * @return list of journal entries ordered by entry date (newest first)
     */
    List<JournalEntry> findByUserOrderByEntryDateDesc(User user);
    
    /**
     * Find all journal entries for a specific user by user ID
     * 
     * @param userId the ID of the user
     * @return list of journal entries ordered by entry date (newest first)
     */
    @Query("SELECT j FROM JournalEntry j WHERE j.user.id = :userId ORDER BY j.entryDate DESC")
    List<JournalEntry> findByUserIdOrderByEntryDateDesc(@Param("userId") Long userId);
    
    /**
     * Find journal entry for a specific user and date
     * 
     * @param user the user
     * @param entryDate the entry date
     * @return Optional containing the journal entry if found
     */
    Optional<JournalEntry> findByUserAndEntryDate(User user, LocalDate entryDate);
    
    /**
     * Find journal entries for a user within a date range
     * 
     * @param user the user
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return list of journal entries within the date range
     */
    @Query("SELECT j FROM JournalEntry j WHERE j.user = :user AND j.entryDate BETWEEN :startDate AND :endDate ORDER BY j.entryDate DESC")
    List<JournalEntry> findByUserAndEntryDateBetween(@Param("user") User user, 
                                                    @Param("startDate") LocalDate startDate, 
                                                    @Param("endDate") LocalDate endDate);
    
    /**
     * Count total journal entries for a user
     * 
     * @param user the user to count entries for
     * @return number of journal entries
     */
    long countByUser(User user);
    
    /**
     * Get total word count for a user
     * 
     * @param user the user
     * @return total word count across all entries
     */
    @Query("SELECT COALESCE(SUM(j.wordCount), 0) FROM JournalEntry j WHERE j.user = :user")
    Long getTotalWordCountByUser(@Param("user") User user);
    
    /**
     * Delete all journal entries for a user
     * 
     * @param user the user to delete entries for
     */
    void deleteByUser(User user);
}
