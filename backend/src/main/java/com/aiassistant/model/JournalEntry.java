package com.aiassistant.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JournalEntry entity representing a user's journal entry
 * 
 * This entity stores daily journal entries with date tracking
 */
@Entity
@Table(name = "journal_entries")
public class JournalEntry {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "word_count")
    private Integer wordCount = 0;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public JournalEntry() {}
    
    public JournalEntry(User user, LocalDate entryDate, String content) {
        this.user = user;
        this.entryDate = entryDate;
        this.content = content;
        this.wordCount = content != null ? content.trim().split("\\s+").length : 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // JPA lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (content != null) {
            wordCount = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (content != null) {
            wordCount = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public LocalDate getEntryDate() {
        return entryDate;
    }
    
    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
        if (content != null) {
            this.wordCount = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
        }
    }
    
    public Integer getWordCount() {
        return wordCount;
    }
    
    public void setWordCount(Integer wordCount) {
        this.wordCount = wordCount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "JournalEntry{" +
                "id=" + id +
                ", entryDate=" + entryDate +
                ", wordCount=" + wordCount +
                ", createdAt=" + createdAt +
                '}';
    }
}
