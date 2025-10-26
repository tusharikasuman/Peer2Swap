package com.aiassistant.repository;

import com.aiassistant.model.Task;
import com.aiassistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for Task entity
 * 
 * Provides CRUD operations and custom query methods for Task management
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    /**
     * Find all tasks for a specific user
     * 
     * @param user the user to find tasks for
     * @return list of tasks ordered by creation date (newest first)
     */
    List<Task> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * Find all tasks for a specific user by user ID
     * 
     * @param userId the ID of the user
     * @return list of tasks ordered by creation date (newest first)
     */
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId ORDER BY t.createdAt DESC")
    List<Task> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * Find completed tasks for a user
     * 
     * @param user the user
     * @param completed completion status
     * @return list of tasks with specified completion status
     */
    List<Task> findByUserAndCompleted(User user, Boolean completed);
    
    /**
     * Find tasks by priority for a user
     * 
     * @param user the user
     * @param priority the priority level
     * @return list of tasks with specified priority
     */
    List<Task> findByUserAndPriority(User user, Task.Priority priority);
    
    /**
     * Count total tasks for a user
     * 
     * @param user the user to count tasks for
     * @return number of tasks
     */
    long countByUser(User user);
    
    /**
     * Count completed tasks for a user
     * 
     * @param user the user
     * @param completed completion status
     * @return number of tasks with specified completion status
     */
    long countByUserAndCompleted(User user, Boolean completed);
    
    /**
     * Delete all tasks for a user
     * 
     * @param user the user to delete tasks for
     */
    void deleteByUser(User user);
    
    /**
     * Delete completed tasks for a user
     * 
     * @param user the user
     * @param completed completion status
     */
    void deleteByUserAndCompleted(User user, Boolean completed);
}
