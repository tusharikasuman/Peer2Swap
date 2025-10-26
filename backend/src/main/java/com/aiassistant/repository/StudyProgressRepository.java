package com.aiassistant.repository;

import com.aiassistant.model.StudyProgress;
import com.aiassistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for StudyProgress entity
 * 
 * Provides CRUD operations and custom query methods for StudyProgress management
 */
@Repository
public interface StudyProgressRepository extends JpaRepository<StudyProgress, Long> {
    
    /**
     * Find all study progress entries for a specific user
     * 
     * @param user the user to find progress for
     * @return list of study progress entries ordered by progress date (newest first)
     */
    List<StudyProgress> findByUserOrderByProgressDateDesc(User user);
    
    /**
     * Find all study progress entries for a specific user by user ID
     * 
     * @param userId the ID of the user
     * @return list of study progress entries ordered by progress date (newest first)
     */
    @Query("SELECT s FROM StudyProgress s WHERE s.user.id = :userId ORDER BY s.progressDate DESC")
    List<StudyProgress> findByUserIdOrderByProgressDateDesc(@Param("userId") Long userId);
    
    /**
     * Find study progress for a specific user and subject
     * 
     * @param user the user
     * @param subject the subject
     * @return list of study progress entries for the subject
     */
    List<StudyProgress> findByUserAndSubjectOrderByProgressDateDesc(User user, String subject);
    
    /**
     * Find latest study progress for a specific user and subject
     * 
     * @param user the user
     * @param subject the subject
     * @return Optional containing the latest study progress entry
     */
    @Query("SELECT s FROM StudyProgress s WHERE s.user = :user AND s.subject = :subject ORDER BY s.progressDate DESC")
    Optional<StudyProgress> findLatestByUserAndSubject(@Param("user") User user, @Param("subject") String subject);
    
    /**
     * Find study progress entries for a user within a date range
     * 
     * @param user the user
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return list of study progress entries within the date range
     */
    @Query("SELECT s FROM StudyProgress s WHERE s.user = :user AND s.progressDate BETWEEN :startDate AND :endDate ORDER BY s.progressDate DESC")
    List<StudyProgress> findByUserAndProgressDateBetween(@Param("user") User user, 
                                                        @Param("startDate") LocalDate startDate, 
                                                        @Param("endDate") LocalDate endDate);
    
    /**
     * Get distinct subjects for a user
     * 
     * @param user the user
     * @return list of distinct subjects
     */
    @Query("SELECT DISTINCT s.subject FROM StudyProgress s WHERE s.user = :user ORDER BY s.subject")
    List<String> findDistinctSubjectsByUser(@Param("user") User user);
    
    /**
     * Get average progress for a user across all subjects
     * 
     * @param user the user
     * @return average progress percentage
     */
    @Query("SELECT AVG(s.progressPercentage) FROM StudyProgress s WHERE s.user = :user")
    Double getAverageProgressByUser(@Param("user") User user);
    
    /**
     * Get total study time for a user
     * 
     * @param user the user
     * @return total study time in minutes
     */
    @Query("SELECT COALESCE(SUM(s.timeSpentMinutes), 0) FROM StudyProgress s WHERE s.user = :user")
    Long getTotalStudyTimeByUser(@Param("user") User user);
    
    /**
     * Count total study progress entries for a user
     * 
     * @param user the user to count entries for
     * @return number of study progress entries
     */
    long countByUser(User user);
    
    /**
     * Delete all study progress entries for a user
     * 
     * @param user the user to delete entries for
     */
    void deleteByUser(User user);
}
