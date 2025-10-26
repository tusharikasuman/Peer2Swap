package com.aiassistant.controller;

import com.aiassistant.model.JournalEntry;
import com.aiassistant.model.User;
import com.aiassistant.service.JournalEntryService;
import com.aiassistant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Journal Entries endpoints
 * 
 * Handles journal entry operations including CRUD operations
 */
@RestController
@RequestMapping("/journal")
@CrossOrigin(origins = "*")
public class JournalController {
    
    @Autowired
    private JournalEntryService journalEntryService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Create or update a journal entry
     * 
     * @param request the journal entry request containing userId, entryDate, and content
     * @return response with journal entry information or error message
     */
    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveJournalEntry(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String entryDateStr = request.get("entryDate").toString();
            String content = request.get("content").toString();
            
            // Parse date
            LocalDate entryDate;
            try {
                entryDate = LocalDate.parse(entryDateStr);
            } catch (Exception e) {
                entryDate = LocalDate.now(); // Default to today
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Save journal entry
            JournalEntry entry = journalEntryService.saveJournalEntry(user, entryDate, content);
            
            response.put("success", true);
            response.put("message", "Journal entry saved successfully");
            response.put("entry", Map.of(
                "id", entry.getId(),
                "entryDate", entry.getEntryDate(),
                "content", entry.getContent(),
                "wordCount", entry.getWordCount(),
                "createdAt", entry.getCreatedAt(),
                "updatedAt", entry.getUpdatedAt()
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
            response.put("message", "Failed to save journal entry: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get all journal entries for a user
     * 
     * @param userId the user ID
     * @return response with list of journal entries
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getJournalEntriesByUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get journal entries
            List<JournalEntry> entries = journalEntryService.getJournalEntriesByUser(user);
            
            response.put("success", true);
            response.put("message", "Journal entries retrieved successfully");
            response.put("entries", entries.stream().map(entry -> Map.of(
                "id", entry.getId(),
                "entryDate", entry.getEntryDate(),
                "content", entry.getContent(),
                "wordCount", entry.getWordCount(),
                "createdAt", entry.getCreatedAt(),
                "updatedAt", entry.getUpdatedAt()
            )).toList());
            response.put("totalEntries", entries.size());
            response.put("totalWordCount", journalEntryService.getTotalWordCount(user));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve journal entries: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get journal entry for a specific date
     * 
     * @param userId the user ID
     * @param entryDate the entry date
     * @return response with journal entry information
     */
    @GetMapping("/user/{userId}/date/{entryDate}")
    public ResponseEntity<Map<String, Object>> getJournalEntryByDate(@PathVariable Long userId, @PathVariable String entryDate) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Parse date
            LocalDate date;
            try {
                date = LocalDate.parse(entryDate);
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Invalid date format. Use YYYY-MM-DD");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get journal entry
            JournalEntry entry = journalEntryService.getJournalEntryByDate(user, date)
                .orElse(null);
            
            if (entry != null) {
                response.put("success", true);
                response.put("message", "Journal entry retrieved successfully");
                response.put("entry", Map.of(
                    "id", entry.getId(),
                    "entryDate", entry.getEntryDate(),
                    "content", entry.getContent(),
                    "wordCount", entry.getWordCount(),
                    "createdAt", entry.getCreatedAt(),
                    "updatedAt", entry.getUpdatedAt()
                ));
            } else {
                response.put("success", true);
                response.put("message", "No journal entry found for this date");
                response.put("entry", null);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve journal entry: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get journal entries for a date range
     * 
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return response with list of journal entries
     */
    @GetMapping("/user/{userId}/range")
    public ResponseEntity<Map<String, Object>> getJournalEntriesByRange(
            @PathVariable Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Parse dates
            LocalDate start, end;
            try {
                start = LocalDate.parse(startDate);
                end = LocalDate.parse(endDate);
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Invalid date format. Use YYYY-MM-DD");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get journal entries
            List<JournalEntry> entries = journalEntryService.getJournalEntriesByDateRange(user, start, end);
            
            response.put("success", true);
            response.put("message", "Journal entries retrieved successfully");
            response.put("entries", entries.stream().map(entry -> Map.of(
                "id", entry.getId(),
                "entryDate", entry.getEntryDate(),
                "content", entry.getContent(),
                "wordCount", entry.getWordCount(),
                "createdAt", entry.getCreatedAt(),
                "updatedAt", entry.getUpdatedAt()
            )).toList());
            response.put("totalEntries", entries.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve journal entries: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get recent journal entries
     * 
     * @param userId the user ID
     * @param days the number of days to look back
     * @return response with list of recent journal entries
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<Map<String, Object>> getRecentJournalEntries(@PathVariable Long userId, @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get recent journal entries
            List<JournalEntry> entries = journalEntryService.getRecentJournalEntries(user, days);
            
            response.put("success", true);
            response.put("message", "Recent journal entries retrieved successfully");
            response.put("entries", entries.stream().map(entry -> Map.of(
                "id", entry.getId(),
                "entryDate", entry.getEntryDate(),
                "content", entry.getContent(),
                "wordCount", entry.getWordCount(),
                "createdAt", entry.getCreatedAt(),
                "updatedAt", entry.getUpdatedAt()
            )).toList());
            response.put("totalEntries", entries.size());
            response.put("days", days);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve recent journal entries: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Delete a journal entry
     * 
     * @param entryId the journal entry ID
     * @return response confirming deletion
     */
    @DeleteMapping("/{entryId}")
    public ResponseEntity<Map<String, Object>> deleteJournalEntry(@PathVariable Long entryId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            journalEntryService.deleteJournalEntry(entryId);
            
            response.put("success", true);
            response.put("message", "Journal entry deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete journal entry: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
