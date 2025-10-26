package com.aiassistant.service;

import com.aiassistant.model.Note;
import com.aiassistant.model.User;
import com.aiassistant.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Note management
 * 
 * Handles business logic for note operations including CRUD operations
 */
@Service
public class NoteService {
    
    @Autowired
    private NoteRepository noteRepository;
    
    /**
     * Create a new note
     * 
     * @param user the user creating the note
     * @param title the note title
     * @param content the note content
     * @return the created note
     */
    public Note createNote(User user, String title, String content) {
        Note note = new Note(user, title, content);
        return noteRepository.save(note);
    }
    
    /**
     * Update an existing note
     * 
     * @param noteId the ID of the note to update
     * @param title the new title
     * @param content the new content
     * @return the updated note
     * @throws IllegalArgumentException if note not found
     */
    public Note updateNote(Long noteId, String title, String content) {
        Note note = noteRepository.findById(noteId)
            .orElseThrow(() -> new IllegalArgumentException("Note not found with ID: " + noteId));
        
        note.setTitle(title);
        note.setContent(content);
        return noteRepository.save(note);
    }
    
    /**
     * Get all notes for a user
     * 
     * @param user the user
     * @return list of notes ordered by creation date (newest first)
     */
    public List<Note> getNotesByUser(User user) {
        return noteRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    /**
     * Get all notes for a user by user ID
     * 
     * @param userId the ID of the user
     * @return list of notes ordered by creation date (newest first)
     */
    public List<Note> getNotesByUserId(Long userId) {
        return noteRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * Get a specific note by ID
     * 
     * @param noteId the note ID
     * @return Optional containing the note if found
     */
    public Optional<Note> getNoteById(Long noteId) {
        return noteRepository.findById(noteId);
    }
    
    /**
     * Search notes by title
     * 
     * @param user the user
     * @param title the title text to search for
     * @return list of matching notes
     */
    public List<Note> searchNotesByTitle(User user, String title) {
        return noteRepository.findByUserAndTitleContainingIgnoreCase(user, title);
    }
    
    /**
     * Delete a note
     * 
     * @param noteId the ID of the note to delete
     * @throws IllegalArgumentException if note not found
     */
    public void deleteNote(Long noteId) {
        if (!noteRepository.existsById(noteId)) {
            throw new IllegalArgumentException("Note not found with ID: " + noteId);
        }
        noteRepository.deleteById(noteId);
    }
    
    /**
     * Delete all notes for a user
     * 
     * @param user the user
     */
    public void deleteAllNotesByUser(User user) {
        noteRepository.deleteByUser(user);
    }
    
    /**
     * Get total note count for a user
     * 
     * @param user the user
     * @return number of notes
     */
    public long getNoteCount(User user) {
        return noteRepository.countByUser(user);
    }
}
