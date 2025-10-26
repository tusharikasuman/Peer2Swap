package com.aiassistant.service;

import com.aiassistant.model.Task;
import com.aiassistant.model.User;
import com.aiassistant.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Task management
 * 
 * Handles business logic for task operations including CRUD operations
 */
@Service
public class TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
    
    /**
     * Create a new task
     * 
     * @param user the user creating the task
     * @param text the task text
     * @param priority the task priority
     * @return the created task
     */
    public Task createTask(User user, String text, Task.Priority priority) {
        Task task = new Task(user, text, priority);
        return taskRepository.save(task);
    }
    
    /**
     * Update an existing task
     * 
     * @param taskId the ID of the task to update
     * @param text the new task text
     * @param priority the new priority
     * @param completed the completion status
     * @return the updated task
     * @throws IllegalArgumentException if task not found
     */
    public Task updateTask(Long taskId, String text, Task.Priority priority, Boolean completed) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));
        
        task.setText(text);
        task.setPriority(priority);
        task.setCompleted(completed);
        return taskRepository.save(task);
    }
    
    /**
     * Toggle task completion status
     * 
     * @param taskId the ID of the task to toggle
     * @return the updated task
     * @throws IllegalArgumentException if task not found
     */
    public Task toggleTaskCompletion(Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + taskId));
        
        task.setCompleted(!task.getCompleted());
        return taskRepository.save(task);
    }
    
    /**
     * Get all tasks for a user
     * 
     * @param user the user
     * @return list of tasks ordered by creation date (newest first)
     */
    public List<Task> getTasksByUser(User user) {
        return taskRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    /**
     * Get all tasks for a user by user ID
     * 
     * @param userId the ID of the user
     * @return list of tasks ordered by creation date (newest first)
     */
    public List<Task> getTasksByUserId(Long userId) {
        return taskRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * Get completed tasks for a user
     * 
     * @param user the user
     * @param completed completion status
     * @return list of tasks with specified completion status
     */
    public List<Task> getTasksByCompletionStatus(User user, Boolean completed) {
        return taskRepository.findByUserAndCompleted(user, completed);
    }
    
    /**
     * Get tasks by priority for a user
     * 
     * @param user the user
     * @param priority the priority level
     * @return list of tasks with specified priority
     */
    public List<Task> getTasksByPriority(User user, Task.Priority priority) {
        return taskRepository.findByUserAndPriority(user, priority);
    }
    
    /**
     * Get a specific task by ID
     * 
     * @param taskId the task ID
     * @return Optional containing the task if found
     */
    public Optional<Task> getTaskById(Long taskId) {
        return taskRepository.findById(taskId);
    }
    
    /**
     * Delete a task
     * 
     * @param taskId the ID of the task to delete
     * @throws IllegalArgumentException if task not found
     */
    public void deleteTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new IllegalArgumentException("Task not found with ID: " + taskId);
        }
        taskRepository.deleteById(taskId);
    }
    
    /**
     * Delete all completed tasks for a user
     * 
     * @param user the user
     */
    public void deleteCompletedTasks(User user) {
        taskRepository.deleteByUserAndCompleted(user, true);
    }
    
    /**
     * Delete all tasks for a user
     * 
     * @param user the user
     */
    public void deleteAllTasksByUser(User user) {
        taskRepository.deleteByUser(user);
    }
    
    /**
     * Get total task count for a user
     * 
     * @param user the user
     * @return number of tasks
     */
    public long getTaskCount(User user) {
        return taskRepository.countByUser(user);
    }
    
    /**
     * Get completed task count for a user
     * 
     * @param user the user
     * @return number of completed tasks
     */
    public long getCompletedTaskCount(User user) {
        return taskRepository.countByUserAndCompleted(user, true);
    }
    
    /**
     * Get task completion percentage for a user
     * 
     * @param user the user
     * @return completion percentage (0-100)
     */
    public double getTaskCompletionPercentage(User user) {
        long totalTasks = getTaskCount(user);
        if (totalTasks == 0) {
            return 0.0;
        }
        long completedTasks = getCompletedTaskCount(user);
        return (double) completedTasks / totalTasks * 100;
    }
}
