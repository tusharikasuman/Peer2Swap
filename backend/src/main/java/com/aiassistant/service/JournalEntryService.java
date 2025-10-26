package com.aiassistant.service;

import com.aiassistant.model.JournalEntry;
import com.aiassistant.model.User;
import com.aiassistant.repository.JournalEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service class for JournalEntry management
 * 
 * Handles business logic for journal entry operations including CRUD operations
 */
@Service
public class JournalEntryService {
    
    @Autowired
    private JournalEntryRepository journalEntryRepository;
    
    /**
     * Create or update a journal entry for a specific date
     * 
     * @param user the user creating/updating the entry
     * @param entryDate the date of the entry
     * @param content the journal content
     * @return the created or updated journal entry
     */
    public JournalEntry saveJournalEntry(User user, LocalDate entryDate, String content) {
        Optional<JournalEntry> existingEntry = journalEntryRepository.findByUserAndEntryDate(user, entryDate);
        
        if (existingEntry.isPresent()) {
            JournalEntry entry = existingEntry.get();
            entry.setContent(content);
            return journalEntryRepository.save(entry);
        } else {
            JournalEntry entry = new JournalEntry(user, entryDate, content);
            return journalEntryRepository.save(entry);
        }
    }
    
    /**
     * Get all journal entries for a user
     * 
     * @param user the user
     * @return list of journal entries ordered by entry date (newest first)
     */
    public List<JournalEntry> getJournalEntriesByUser(User user) {
        return journalEntryRepository.findByUserOrderByEntryDateDesc(user);
    }
    
    /**
     * Get all journal entries for a user by user ID
     * 
     * @param userId the ID of the user
     * @return list of journal entries ordered by entry date (newest first)
     */
    public List<JournalEntry> getJournalEntriesByUserId(Long userId) {
        return journalEntryRepository.findByUserIdOrderByEntryDateDesc(userId);
    }
    
    /**
     * Get journal entry for a specific user and date
     * 
     * @param user the user
     * @param entryDate the entry date
     * @return Optional containing the journal entry if found
     */
    public Optional<JournalEntry> getJournalEntryByDate(User user, LocalDate entryDate) {
        return journalEntryRepository.findByUserAndEntryDate(user, entryDate);
    }
    
    /**
     * Get journal entries for a user within a date range
     * 
     * @param user the user
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return list of journal entries within the date range
     */
    public List<JournalEntry> getJournalEntriesByDateRange(User user, LocalDate startDate, LocalDate endDate) {
        return journalEntryRepository.findByUserAndEntryDateBetween(user, startDate, endDate);
    }
    
    /**
     * Get a specific journal entry by ID
     * 
     * @param entryId the journal entry ID
     * @return Optional containing the journal entry if found
     */
    public Optional<JournalEntry> getJournalEntryById(Long entryId) {
        return journalEntryRepository.findById(entryId);
    }
    
    /**
     * Delete a journal entry
     * 
     * @param entryId the ID of the journal entry to delete
     * @throws IllegalArgumentException if journal entry not found
     */
    public void deleteJournalEntry(Long entryId) {
        if (!journalEntryRepository.existsById(entryId)) {
            throw new IllegalArgumentException("Journal entry not found with ID: " + entryId);
        }
        journalEntryRepository.deleteById(entryId);
    }
    
    /**
     * Delete journal entry for a specific user and date
     * 
     * @param user the user
     * @param entryDate the entry date
     */
    public void deleteJournalEntryByDate(User user, LocalDate entryDate) {
        Optional<JournalEntry> entry = journalEntryRepository.findByUserAndEntryDate(user, entryDate);
        if (entry.isPresent()) {
            journalEntryRepository.delete(entry.get());
        }
    }
    
    /**
     * Delete all journal entries for a user
     * 
     * @param user the user
     */
    public void deleteAllJournalEntriesByUser(User user) {
        journalEntryRepository.deleteByUser(user);
    }
    
    /**
     * Get total journal entry count for a user
     * 
     * @param user the user
     * @return number of journal entries
     */
    public long getJournalEntryCount(User user) {
        return journalEntryRepository.countByUser(user);
    }
    
    /**
     * Get total word count for a user across all journal entries
     * 
     * @param user the user
     * @return total word count
     */
    public long getTotalWordCount(User user) {
        return journalEntryRepository.getTotalWordCountByUser(user);
    }
    
    /**
     * Get journal entries for the last N days
     * 
     * @param user the user
     * @param days the number of days to look back
     * @return list of journal entries for the last N days
     */
    public List<JournalEntry> getRecentJournalEntries(User user, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        return getJournalEntriesByDateRange(user, startDate, endDate);
    }
}
