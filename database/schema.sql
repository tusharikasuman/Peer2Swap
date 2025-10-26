-- AI Assistant Database Schema
-- Create database and tables for the AI Learning Assistant application

CREATE DATABASE IF NOT EXISTS ai_assistant;
USE ai_assistant;

-- Users table to store user credentials
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Chat messages table to store conversation history
CREATE TABLE IF NOT EXISTS chat_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_message TEXT NOT NULL,
    ai_response TEXT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Notes table to store user notes
CREATE TABLE IF NOT EXISTS notes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Tasks table to store user tasks
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    text VARCHAR(500) NOT NULL,
    priority ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Journal entries table to store daily journal entries
CREATE TABLE IF NOT EXISTS journal_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    entry_date DATE NOT NULL,
    content TEXT,
    word_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_date (user_id, entry_date)
);

-- Study progress table to store study progress tracking
CREATE TABLE IF NOT EXISTS study_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    subject VARCHAR(100) NOT NULL,
    progress_percentage INT NOT NULL DEFAULT 0,
    time_spent_minutes INT DEFAULT 0,
    progress_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_user_id ON chat_message(user_id);
CREATE INDEX idx_timestamp ON chat_message(timestamp);
CREATE INDEX idx_username ON users(username);
CREATE INDEX idx_notes_user_id ON notes(user_id);
CREATE INDEX idx_notes_created_at ON notes(created_at);
CREATE INDEX idx_tasks_user_id ON tasks(user_id);
CREATE INDEX idx_tasks_completed ON tasks(completed);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_journal_user_id ON journal_entries(user_id);
CREATE INDEX idx_journal_entry_date ON journal_entries(entry_date);
CREATE INDEX idx_progress_user_id ON study_progress(user_id);
CREATE INDEX idx_progress_subject ON study_progress(subject);
CREATE INDEX idx_progress_date ON study_progress(progress_date);

-- Insert sample data for testing (optional)
INSERT INTO users (username, password) VALUES 
('testuser', 'password123'),
('demo', 'demo123');

-- Sample chat messages
INSERT INTO chat_message (user_id, user_message, ai_response) VALUES 
(1, 'Hello, how are you?', 'Hello! I am doing well, thank you for asking. How can I help you today?'),
(1, 'What is machine learning?', 'Machine learning is a subset of artificial intelligence that enables computers to learn and improve from experience without being explicitly programmed. It involves algorithms that can identify patterns in data and make predictions or decisions.'),
(2, 'Explain neural networks', 'Neural networks are computing systems inspired by biological neural networks. They consist of interconnected nodes (neurons) that process information using a connectionist approach to computation. Each connection can transmit signals to other neurons, and the receiving neuron processes the signal and signals downstream neurons connected to it.');

-- Sample notes
INSERT INTO notes (user_id, title, content) VALUES 
(1, 'Java Basics', 'Java is an object-oriented programming language. Key concepts include classes, objects, inheritance, polymorphism, and encapsulation.'),
(1, 'Spring Boot Notes', 'Spring Boot is a framework that simplifies the development of Spring applications. It provides auto-configuration, embedded servers, and many other features.'),
(2, 'Database Design', 'Database design involves creating a logical structure for storing data efficiently. Key concepts include normalization, relationships, and indexing.');

-- Sample tasks
INSERT INTO tasks (user_id, text, priority, completed) VALUES 
(1, 'Complete Java assignment', 'HIGH', FALSE),
(1, 'Review Spring Boot documentation', 'MEDIUM', TRUE),
(1, 'Practice coding problems', 'LOW', FALSE),
(2, 'Design database schema', 'HIGH', FALSE),
(2, 'Write SQL queries', 'MEDIUM', FALSE);

-- Sample journal entries
INSERT INTO journal_entries (user_id, entry_date, content, word_count) VALUES 
(1, '2024-01-15', 'Today I learned about Java collections and how to use ArrayList, HashMap, and other data structures. The concepts are becoming clearer with practice.', 25),
(1, '2024-01-16', 'Started working on Spring Boot project. The auto-configuration feature is really helpful and saves a lot of time in setup.', 20),
(2, '2024-01-15', 'Focused on database normalization today. Understanding the different normal forms and when to apply them is crucial for good database design.', 22);

-- Sample study progress
INSERT INTO study_progress (user_id, subject, progress_percentage, time_spent_minutes, progress_date) VALUES 
(1, 'Java Programming', 75, 120, '2024-01-15'),
(1, 'Spring Boot', 60, 90, '2024-01-15'),
(1, 'Database Design', 85, 150, '2024-01-15'),
(2, 'Database Design', 70, 100, '2024-01-15'),
(2, 'SQL', 80, 120, '2024-01-15');
