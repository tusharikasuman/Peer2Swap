package com.aiassistant.controller;

import com.aiassistant.model.Task;
import com.aiassistant.model.User;
import com.aiassistant.service.TaskService;
import com.aiassistant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Tasks endpoints
 * 
 * Handles task operations including CRUD operations
 */
@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Create a new task
     * 
     * @param request the task creation request containing userId, text, and priority
     * @return response with task information or error message
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createTask(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String text = request.get("text").toString();
            String priorityStr = request.get("priority").toString();
            
            // Validate input
            if (text == null || text.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Task text is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Parse priority
            Task.Priority priority;
            try {
                priority = Task.Priority.valueOf(priorityStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                priority = Task.Priority.MEDIUM; // Default priority
            }
            
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Create task
            Task task = taskService.createTask(user, text.trim(), priority);
            
            response.put("success", true);
            response.put("message", "Task created successfully");
            response.put("task", Map.of(
                "id", task.getId(),
                "text", task.getText(),
                "priority", task.getPriority().toString(),
                "completed", task.getCompleted(),
                "createdAt", task.getCreatedAt(),
                "updatedAt", task.getUpdatedAt()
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
            response.put("message", "Failed to create task: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Update an existing task
     * 
     * @param taskId the ID of the task to update
     * @param request the task update request containing text, priority, and completed status
     * @return response with updated task information or error message
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> updateTask(@PathVariable Long taskId, @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String text = request.get("text").toString();
            String priorityStr = request.get("priority").toString();
            Boolean completed = Boolean.valueOf(request.get("completed").toString());
            
            // Validate input
            if (text == null || text.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Task text is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Parse priority
            Task.Priority priority;
            try {
                priority = Task.Priority.valueOf(priorityStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                priority = Task.Priority.MEDIUM; // Default priority
            }
            
            // Update task
            Task task = taskService.updateTask(taskId, text.trim(), priority, completed);
            
            response.put("success", true);
            response.put("message", "Task updated successfully");
            response.put("task", Map.of(
                "id", task.getId(),
                "text", task.getText(),
                "priority", task.getPriority().toString(),
                "completed", task.getCompleted(),
                "createdAt", task.getCreatedAt(),
                "updatedAt", task.getUpdatedAt()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update task: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Toggle task completion status
     * 
     * @param taskId the ID of the task to toggle
     * @return response with updated task information
     */
    @PutMapping("/{taskId}/toggle")
    public ResponseEntity<Map<String, Object>> toggleTaskCompletion(@PathVariable Long taskId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Task task = taskService.toggleTaskCompletion(taskId);
            
            response.put("success", true);
            response.put("message", "Task completion status updated");
            response.put("task", Map.of(
                "id", task.getId(),
                "text", task.getText(),
                "priority", task.getPriority().toString(),
                "completed", task.getCompleted(),
                "createdAt", task.getCreatedAt(),
                "updatedAt", task.getUpdatedAt()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to toggle task completion: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get all tasks for a user
     * 
     * @param userId the user ID
     * @return response with list of tasks
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getTasksByUser(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get tasks
            List<Task> tasks = taskService.getTasksByUser(user);
            
            response.put("success", true);
            response.put("message", "Tasks retrieved successfully");
            response.put("tasks", tasks.stream().map(task -> Map.of(
                "id", task.getId(),
                "text", task.getText(),
                "priority", task.getPriority().toString(),
                "completed", task.getCompleted(),
                "createdAt", task.getCreatedAt(),
                "updatedAt", task.getUpdatedAt()
            )).toList());
            response.put("totalTasks", tasks.size());
            response.put("completedTasks", taskService.getCompletedTaskCount(user));
            response.put("completionPercentage", taskService.getTaskCompletionPercentage(user));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve tasks: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get tasks by completion status
     * 
     * @param userId the user ID
     * @param completed the completion status
     * @return response with list of tasks
     */
    @GetMapping("/user/{userId}/status/{completed}")
    public ResponseEntity<Map<String, Object>> getTasksByStatus(@PathVariable Long userId, @PathVariable Boolean completed) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            // Get tasks by status
            List<Task> tasks = taskService.getTasksByCompletionStatus(user, completed);
            
            response.put("success", true);
            response.put("message", "Tasks retrieved successfully");
            response.put("tasks", tasks.stream().map(task -> Map.of(
                "id", task.getId(),
                "text", task.getText(),
                "priority", task.getPriority().toString(),
                "completed", task.getCompleted(),
                "createdAt", task.getCreatedAt(),
                "updatedAt", task.getUpdatedAt()
            )).toList());
            response.put("totalTasks", tasks.size());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to retrieve tasks: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Delete a task
     * 
     * @param taskId the task ID
     * @return response confirming deletion
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Map<String, Object>> deleteTask(@PathVariable Long taskId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            taskService.deleteTask(taskId);
            
            response.put("success", true);
            response.put("message", "Task deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete task: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Delete all completed tasks for a user
     * 
     * @param userId the user ID
     * @return response confirming deletion
     */
    @DeleteMapping("/user/{userId}/completed")
    public ResponseEntity<Map<String, Object>> deleteCompletedTasks(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find user
            User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
            
            taskService.deleteCompletedTasks(user);
            
            response.put("success", true);
            response.put("message", "Completed tasks deleted successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete completed tasks: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
