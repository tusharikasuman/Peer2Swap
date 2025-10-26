package com.aiassistant.service;

import com.aiassistant.model.StudyProgress;
import com.aiassistant.model.User;
import com.aiassistant.repository.StudyProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for StudyProgress management
 * 
 * Handles business logic for study progress operations including CRUD operations
 */
@Service
public class StudyProgressService {
    
    @Autowired
    private StudyProgressRepository studyProgressRepository;
    
    /**
     * Create or update study progress for a subject
     * 
     * @param user the user
     * @param subject the subject
     * @param progressPercentage the progress percentage (0-100)
     * @param timeSpentMinutes the time spent in minutes
     * @return the created or updated study progress entry
     */
    public StudyProgress saveStudyProgress(User user, String subject, Integer progressPercentage, Integer timeSpentMinutes) {
        Optional<StudyProgress> existingProgress = studyProgressRepository.findLatestByUserAndSubject(user, subject);
        
        if (existingProgress.isPresent() && existingProgress.get().getProgressDate().equals(LocalDate.now())) {
            // Update existing entry for today
            StudyProgress progress = existingProgress.get();
            progress.setProgressPercentage(progressPercentage);
            progress.setTimeSpentMinutes(timeSpentMinutes);
            return studyProgressRepository.save(progress);
        } else {
            // Create new entry
            StudyProgress progress = new StudyProgress(user, subject, progressPercentage, timeSpentMinutes);
            return studyProgressRepository.save(progress);
        }
    }
    
    /**
     * Get all study progress entries for a user
     * 
     * @param user the user
     * @return list of study progress entries ordered by progress date (newest first)
     */
    public List<StudyProgress> getStudyProgressByUser(User user) {
        return studyProgressRepository.findByUserOrderByProgressDateDesc(user);
    }
    
    /**
     * Get all study progress entries for a user by user ID
     * 
     * @param userId the ID of the user
     * @return list of study progress entries ordered by progress date (newest first)
     */
    public List<StudyProgress> getStudyProgressByUserId(Long userId) {
        return studyProgressRepository.findByUserIdOrderByProgressDateDesc(userId);
    }
    
    /**
     * Get study progress for a specific subject
     * 
     * @param user the user
     * @param subject the subject
     * @return list of study progress entries for the subject
     */
    public List<StudyProgress> getStudyProgressBySubject(User user, String subject) {
        return studyProgressRepository.findByUserAndSubjectOrderByProgressDateDesc(user, subject);
    }
    
    /**
     * Get latest study progress for a specific subject
     * 
     * @param user the user
     * @param subject the subject
     * @return Optional containing the latest study progress entry
     */
    public Optional<StudyProgress> getLatestStudyProgressBySubject(User user, String subject) {
        return studyProgressRepository.findLatestByUserAndSubject(user, subject);
    }
    
    /**
     * Get study progress entries for a user within a date range
     * 
     * @param user the user
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return list of study progress entries within the date range
     */
    public List<StudyProgress> getStudyProgressByDateRange(User user, LocalDate startDate, LocalDate endDate) {
        return studyProgressRepository.findByUserAndProgressDateBetween(user, startDate, endDate);
    }
    
    /**
     * Get all subjects for a user
     * 
     * @param user the user
     * @return list of distinct subjects
     */
    public List<String> getSubjectsByUser(User user) {
        return studyProgressRepository.findDistinctSubjectsByUser(user);
    }
    
    /**
     * Get current progress summary for all subjects
     * 
     * @param user the user
     * @return Map of subject names to their latest progress percentages
     */
    public Map<String, Integer> getCurrentProgressSummary(User user) {
        List<String> subjects = getSubjectsByUser(user);
        return subjects.stream()
            .collect(Collectors.toMap(
                subject -> subject,
                subject -> studyProgressRepository.findLatestByUserAndSubject(user, subject)
                    .map(StudyProgress::getProgressPercentage)
                    .orElse(0)
            ));
    }
    
    /**
     * Get time spent summary for all subjects
     * 
     * @param user the user
     * @return Map of subject names to their total time spent in minutes
     */
    public Map<String, Integer> getTimeSpentSummary(User user) {
        List<StudyProgress> allProgress = getStudyProgressByUser(user);
        return allProgress.stream()
            .collect(Collectors.groupingBy(
                StudyProgress::getSubject,
                Collectors.summingInt(StudyProgress::getTimeSpentMinutes)
            ));
    }
    
    /**
     * Get a specific study progress entry by ID
     * 
     * @param progressId the study progress ID
     * @return Optional containing the study progress entry if found
     */
    public Optional<StudyProgress> getStudyProgressById(Long progressId) {
        return studyProgressRepository.findById(progressId);
    }
    
    /**
     * Delete a study progress entry
     * 
     * @param progressId the ID of the study progress entry to delete
     * @throws IllegalArgumentException if study progress entry not found
     */
    public void deleteStudyProgress(Long progressId) {
        if (!studyProgressRepository.existsById(progressId)) {
            throw new IllegalArgumentException("Study progress entry not found with ID: " + progressId);
        }
        studyProgressRepository.deleteById(progressId);
    }
    
    /**
     * Delete all study progress entries for a user
     * 
     * @param user the user
     */
    public void deleteAllStudyProgressByUser(User user) {
        studyProgressRepository.deleteByUser(user);
    }
    
    /**
     * Get total study progress entry count for a user
     * 
     * @param user the user
     * @return number of study progress entries
     */
    public long getStudyProgressCount(User user) {
        return studyProgressRepository.countByUser(user);
    }
    
    /**
     * Get average progress for a user across all subjects
     * 
     * @param user the user
     * @return average progress percentage
     */
    public Double getAverageProgress(User user) {
        return studyProgressRepository.getAverageProgressByUser(user);
    }
    
    /**
     * Get total study time for a user
     * 
     * @param user the user
     * @return total study time in minutes
     */
    public Long getTotalStudyTime(User user) {
        return studyProgressRepository.getTotalStudyTimeByUser(user);
    }
    
    /**
     * Get study progress entries for the last N days
     * 
     * @param user the user
     * @param days the number of days to look back
     * @return list of study progress entries for the last N days
     */
    public List<StudyProgress> getRecentStudyProgress(User user, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        return getStudyProgressByDateRange(user, startDate, endDate);
    }
}
