package com.aiassistant.controller;

import com.aiassistant.model.Note;
import com.aiassistant.model.User;
import com.aiassistant.service.NoteService;
import com.aiassistant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Notes endpoints
 * 
 * Handles note operations including CRUD operations
 */
@RestController
@RequestMapping("/notes")
@CrossOrigin(origins = "*")
public class NoteController {
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Create a new note
     * 
     * @param request the note creation request containing userId, title, and content
     * @return response with note information or error message
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createNote(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String title = request.get("title").toString();
            String content = request.get("content").toString();
            
            // Validate input
            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Note title is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Create note
            Note note = noteService.createNote(user, title.trim(), content);
            
            response.put("success", true);
            response.put("message", "Note created successfully");
            response.put("note", Map.of(
                "id", note.getId(),
                "title", note.getTitle(),
                "content", note.getContent(),
                "createdAt", note.getCreatedAt(),
                "updatedAt", note.getUpdatedAt()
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
            response.put("message", "Failed to create note: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Update an existing note
     * 
     * @param noteId the ID of the note to update
     * @param request the note update request containing title and content
     * @return response with updated note information or error message
     */
    @PutMapping("/{noteId}")
    public ResponseEntity<Map<String, Object>> updateNote(@PathVariable Long noteId, @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String title = request.get("title");
            String content = request.get("content");
            
            // Validate input
            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Note title is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Update note
            Note note = noteService.updateNote(noteId, title.trim(), content);
            
            response.put("success", true);
            response.put("message", "Note updated successfully");
            response.put("note", Map.of(
                "id", note.getId(),
                "title", note.getTitle(),
                "content", note.getContent(),
                "createdAt", note.getCreatedAt(),
                "updatedAt", note.getUpdatedAt()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update note: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get all notes for a user
     * 
     * @param userId the user ID
     * @return response with list of notes
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getNotesByUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get notes
            List<Note> notes = noteService.getNotesByUser(user);
            
            response.put("success", true);
            response.put("message", "Notes retrieved successfully");
            response.put("notes", notes.stream().map(note -> Map.of(
                "id", note.getId(),
                "title", note.getTitle(),
                "content", note.getContent(),
                "createdAt", note.getCreatedAt(),
                "updatedAt", note.getUpdatedAt()
            )).toList());
            response.put("totalNotes", notes.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve notes: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get a specific note by ID
     * 
     * @param noteId the note ID
     * @return response with note information
     */
    @GetMapping("/{noteId}")
    public ResponseEntity<Map<String, Object>> getNoteById(@PathVariable Long noteId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Note note = noteService.getNoteById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
            
            response.put("success", true);
            response.put("message", "Note retrieved successfully");
            response.put("note", Map.of(
                "id", note.getId(),
                "title", note.getTitle(),
                "content", note.getContent(),
                "createdAt", note.getCreatedAt(),
                "updatedAt", note.getUpdatedAt()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve note: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Delete a note
     * 
     * @param noteId the note ID
     * @return response confirming deletion
     */
    @DeleteMapping("/{noteId}")
    public ResponseEntity<Map<String, Object>> deleteNote(@PathVariable Long noteId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            noteService.deleteNote(noteId);
            
            response.put("success", true);
            response.put("message", "Note deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete note: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Search notes by title
     * 
     * @param userId the user ID
     * @param title the title to search for
     * @return response with matching notes
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchNotes(@RequestParam Long userId, @RequestParam String title) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Search notes
            List<Note> notes = noteService.searchNotesByTitle(user, title);
            
            response.put("success", true);
            response.put("message", "Search completed successfully");
            response.put("notes", notes.stream().map(note -> Map.of(
                "id", note.getId(),
                "title", note.getTitle(),
                "content", note.getContent(),
                "createdAt", note.getCreatedAt(),
                "updatedAt", note.getUpdatedAt()
            )).toList());
            response.put("totalResults", notes.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to search notes: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
