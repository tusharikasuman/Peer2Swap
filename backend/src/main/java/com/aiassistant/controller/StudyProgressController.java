package com.aiassistant.controller;

import com.aiassistant.model.StudyProgress;
import com.aiassistant.model.User;
import com.aiassistant.service.StudyProgressService;
import com.aiassistant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Study Progress endpoints
 * 
 * Handles study progress operations including CRUD operations
 */
@RestController
@RequestMapping("/progress")
@CrossOrigin(origins = "*")
public class StudyProgressController {
    
    @Autowired
    private StudyProgressService studyProgressService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Create or update study progress
     * 
     * @param request the study progress request containing userId, subject, progressPercentage, and timeSpentMinutes
     * @return response with study progress information or error message
     */
    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveStudyProgress(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String subject = request.get("subject").toString();
            Integer progressPercentage = Integer.valueOf(request.get("progressPercentage").toString());
            Integer timeSpentMinutes = Integer.valueOf(request.get("timeSpentMinutes").toString());
            
            // Validate input
            if (subject == null || subject.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Subject is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (progressPercentage < 0 || progressPercentage > 100) {
                response.put("success", false);
                response.put("message", "Progress percentage must be between 0 and 100");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (timeSpentMinutes < 0) {
                response.put("success", false);
                response.put("message", "Time spent must be non-negative");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Save study progress
            StudyProgress progress = studyProgressService.saveStudyProgress(user, subject.trim(), progressPercentage, timeSpentMinutes);
            
            response.put("success", true);
            response.put("message", "Study progress saved successfully");
            response.put("progress", Map.of(
                "id", progress.getId(),
                "subject", progress.getSubject(),
                "progressPercentage", progress.getProgressPercentage(),
                "timeSpentMinutes", progress.getTimeSpentMinutes(),
                "progressDate", progress.getProgressDate(),
                "createdAt", progress.getCreatedAt(),
                "updatedAt", progress.getUpdatedAt()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "Invalid number format");
            return ResponseEntity.badRequest().body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to save study progress: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get all study progress entries for a user
     * 
     * @param userId the user ID
     * @return response with list of study progress entries
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getStudyProgressByUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get study progress
            List<StudyProgress> progressList = studyProgressService.getStudyProgressByUser(user);
            
            response.put("success", true);
            response.put("message", "Study progress retrieved successfully");
            response.put("progress", progressList.stream().map(progress -> Map.of(
                "id", progress.getId(),
                "subject", progress.getSubject(),
                "progressPercentage", progress.getProgressPercentage(),
                "timeSpentMinutes", progress.getTimeSpentMinutes(),
                "progressDate", progress.getProgressDate(),
                "createdAt", progress.getCreatedAt(),
                "updatedAt", progress.getUpdatedAt()
            )).toList());
            response.put("totalEntries", progressList.size());
            response.put("averageProgress", studyProgressService.getAverageProgress(user));
            response.put("totalStudyTime", studyProgressService.getTotalStudyTime(user));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve study progress: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get study progress for a specific subject
     * 
     * @param userId the user ID
     * @param subject the subject
     * @return response with study progress entries for the subject
     */
    @GetMapping("/user/{userId}/subject/{subject}")
    public ResponseEntity<Map<String, Object>> getStudyProgressBySubject(@PathVariable Long userId, @PathVariable String subject) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get study progress for subject
            List<StudyProgress> progressList = studyProgressService.getStudyProgressBySubject(user, subject);
            
            response.put("success", true);
            response.put("message", "Study progress retrieved successfully");
            response.put("progress", progressList.stream().map(progress -> Map.of(
                "id", progress.getId(),
                "subject", progress.getSubject(),
                "progressPercentage", progress.getProgressPercentage(),
                "timeSpentMinutes", progress.getTimeSpentMinutes(),
                "progressDate", progress.getProgressDate(),
                "createdAt", progress.getCreatedAt(),
                "updatedAt", progress.getUpdatedAt()
            )).toList());
            response.put("totalEntries", progressList.size());
            response.put("subject", subject);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve study progress: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get current progress summary for all subjects
     * 
     * @param userId the user ID
     * @return response with progress summary
     */
    @GetMapping("/user/{userId}/summary")
    public ResponseEntity<Map<String, Object>> getProgressSummary(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get progress summary
            Map<String, Integer> progressSummary = studyProgressService.getCurrentProgressSummary(user);
            Map<String, Integer> timeSpentSummary = studyProgressService.getTimeSpentSummary(user);
            List<String> subjects = studyProgressService.getSubjectsByUser(user);
            
            response.put("success", true);
            response.put("message", "Progress summary retrieved successfully");
            response.put("progressSummary", progressSummary);
            response.put("timeSpentSummary", timeSpentSummary);
            response.put("subjects", subjects);
            response.put("totalSubjects", subjects.size());
            response.put("averageProgress", studyProgressService.getAverageProgress(user));
            response.put("totalStudyTime", studyProgressService.getTotalStudyTime(user));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve progress summary: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get study progress entries for a date range
     * 
     * @param userId the user ID
     * @param startDate the start date
     * @param endDate the end date
     * @return response with list of study progress entries
     */
    @GetMapping("/user/{userId}/range")
    public ResponseEntity<Map<String, Object>> getStudyProgressByRange(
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
            
            // Get study progress
            List<StudyProgress> progressList = studyProgressService.getStudyProgressByDateRange(user, start, end);
            
            response.put("success", true);
            response.put("message", "Study progress retrieved successfully");
            response.put("progress", progressList.stream().map(progress -> Map.of(
                "id", progress.getId(),
                "subject", progress.getSubject(),
                "progressPercentage", progress.getProgressPercentage(),
                "timeSpentMinutes", progress.getTimeSpentMinutes(),
                "progressDate", progress.getProgressDate(),
                "createdAt", progress.getCreatedAt(),
                "updatedAt", progress.getUpdatedAt()
            )).toList());
            response.put("totalEntries", progressList.size());
            response.put("startDate", start);
            response.put("endDate", end);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve study progress: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get recent study progress entries
     * 
     * @param userId the user ID
     * @param days the number of days to look back
     * @return response with list of recent study progress entries
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<Map<String, Object>> getRecentStudyProgress(@PathVariable Long userId, @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get recent study progress
            List<StudyProgress> progressList = studyProgressService.getRecentStudyProgress(user, days);
            
            response.put("success", true);
            response.put("message", "Recent study progress retrieved successfully");
            response.put("progress", progressList.stream().map(progress -> Map.of(
                "id", progress.getId(),
                "subject", progress.getSubject(),
                "progressPercentage", progress.getProgressPercentage(),
                "timeSpentMinutes", progress.getTimeSpentMinutes(),
                "progressDate", progress.getProgressDate(),
                "createdAt", progress.getCreatedAt(),
                "updatedAt", progress.getUpdatedAt()
            )).toList());
            response.put("totalEntries", progressList.size());
            response.put("days", days);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve recent study progress: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Delete a study progress entry
     * 
     * @param progressId the study progress ID
     * @return response confirming deletion
     */
    @DeleteMapping("/{progressId}")
    public ResponseEntity<Map<String, Object>> deleteStudyProgress(@PathVariable Long progressId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            studyProgressService.deleteStudyProgress(progressId);
            
            response.put("success", true);
            response.put("message", "Study progress entry deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete study progress entry: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
