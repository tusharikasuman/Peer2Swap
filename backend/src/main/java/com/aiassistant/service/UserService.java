package com.aiassistant.service;

import com.aiassistant.model.User;
import com.aiassistant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 * Service class for User management
 * 
 * Handles business logic for user operations including registration and authentication
 */
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Register a new user
     * 
     * @param username the username for the new user
     * @param password the password for the new user
     * @return the created user
     * @throws IllegalArgumentException if username already exists
     */
    public User registerUser(String username, String password) {
        // Check if username already exists
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        
        // Create new user
        User user = new User(username, password);
        return userRepository.save(user);
    }
    
    /**
     * Authenticate a user
     * 
     * @param username the username
     * @param password the password
     * @return the user if authentication successful
     * @throws IllegalArgumentException if authentication fails
     */
    public User authenticateUser(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found: " + username);
        }
        
        User user = userOptional.get();
        
        // Simple password validation (in production, use proper password hashing)
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid password");
        }
        
        return user;
    }
    
    /**
     * Find user by username
     * 
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * Find user by ID
     * 
     * @param id the user ID
     * @return Optional containing the user if found
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Check if username exists
     * 
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
}
