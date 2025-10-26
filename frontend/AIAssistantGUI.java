import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * AI Assistant GUI - Modern Java Swing Frontend
 * 
 * This application provides a beautiful, responsive GUI for the AI Learning Assistant
 * Features:
 * - Modern UI with colors and styling
 * - Login/Register functionality
 * - Chat interface with AI
 * - Chat history display
 * - HTTP communication with Spring Boot backend
 */
public class AIAssistantGUI extends JFrame {
    
    // UI Components
    private JPanel mainPanel;
    private JPanel loginPanel;
    private JPanel chatPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton clearButton;
    private JButton historyButton;
    private JButton logoutButton;
    private JLabel statusLabel;
    
    // Application state
    private Long currentUserId;
    private String currentUsername;
    private List<ChatMessage> chatHistory;
    
    // Colors and styling
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color CHAT_BG_COLOR = new Color(255, 255, 255);
    
    // API Configuration
    private static final String BASE_URL = "http://localhost:8080/api";
    
    public AIAssistantGUI() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        showLoginPanel();
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeComponents() {
        // Main panel
        mainPanel = new JPanel(new CardLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Login panel components
        loginPanel = createLoginPanel();
        
        // Chat panel components
        chatPanel = createChatPanel();
        
        // Add panels to main panel
        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(chatPanel, "CHAT");
        
        // Initialize state
        chatHistory = new ArrayList<>();
    }
    
    /**
     * Create the login panel with modern styling
     */
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));
        
        // Title
        JLabel titleLabel = new JLabel("AI Learning Assistant", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 30, 0));
        
        // Login form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(BACKGROUND_COLOR);
        formPanel.setBorder(new LineBorder(PRIMARY_COLOR, 2, true));
        formPanel.setPreferredSize(new Dimension(400, 300));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Username field
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameLabel, gbc);
        
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(new LineBorder(PRIMARY_COLOR, 1));
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(usernameField, gbc);
        
        // Password field
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(passwordLabel, gbc);
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(new LineBorder(PRIMARY_COLOR, 1));
        gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(passwordField, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        JButton loginButton = createStyledButton("Login", PRIMARY_COLOR);
        JButton registerButton = createStyledButton("Register", SECONDARY_COLOR);
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, gbc);
        
        // Status label
        statusLabel = new JLabel("", JLabel.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(DANGER_COLOR);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(statusLabel, gbc);
        
        // Event handlers for login panel
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
        
        // Enter key handling
        ActionListener enterAction = e -> handleLogin();
        usernameField.addActionListener(enterAction);
        passwordField.addActionListener(enterAction);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create the chat panel with modern styling
     */
    private JPanel createChatPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        
        JLabel welcomeLabel = new JLabel("Welcome, " + (currentUsername != null ? currentUsername : "User"));
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        
        logoutButton = createStyledButton("Logout", DANGER_COLOR);
        logoutButton.setPreferredSize(new Dimension(80, 30));
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setBackground(CHAT_BG_COLOR);
        chatArea.setBorder(new LineBorder(PRIMARY_COLOR, 1));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        chatScrollPane.setPreferredSize(new Dimension(600, 400));
        
        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(BACKGROUND_COLOR);
        inputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setBorder(new LineBorder(PRIMARY_COLOR, 1));
        messageField.setPreferredSize(new Dimension(400, 35));
        
        sendButton = createStyledButton("Send", PRIMARY_COLOR);
        sendButton.setPreferredSize(new Dimension(80, 35));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        clearButton = createStyledButton("Clear", DANGER_COLOR);
        historyButton = createStyledButton("History", SECONDARY_COLOR);
        
        buttonPanel.add(clearButton);
        buttonPanel.add(historyButton);
        
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(chatScrollPane, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Create a styled button with modern appearance
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(new LineBorder(color, 1));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    /**
     * Setup the main layout
     */
    private void setupLayout() {
        setTitle("AI Learning Assistant");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        
        add(mainPanel);
    }
    
    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        // Send button and Enter key
        ActionListener sendAction = e -> sendMessage();
        sendButton.addActionListener(sendAction);
        messageField.addActionListener(sendAction);
        
        // Other buttons
        clearButton.addActionListener(e -> clearChat());
        historyButton.addActionListener(e -> loadChatHistory());
        logoutButton.addActionListener(e -> logout());
    }
    
    /**
     * Show the login panel
     */
    private void showLoginPanel() {
        CardLayout layout = (CardLayout) mainPanel.getLayout();
        layout.show(mainPanel, "LOGIN");
        statusLabel.setText("");
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocus();
    }
    
    /**
     * Show the chat panel
     */
    private void showChatPanel() {
        CardLayout layout = (CardLayout) mainPanel.getLayout();
        layout.show(mainPanel, "CHAT");
        messageField.requestFocus();
        
        // Update welcome label
        JLabel welcomeLabel = (JLabel) ((JPanel) chatPanel.getComponent(0)).getComponent(0);
        welcomeLabel.setText("Welcome, " + currentUsername);
        
        // Add welcome message
        addMessageToChat("AI Assistant", "Hello! I'm your AI learning assistant. How can I help you today?");
    }
    
    /**
     * Handle user login
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username and password");
            return;
        }
        
        try {
            String response = makeHttpRequest("POST", "/auth/login", 
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
            
            if (response.contains("\"success\":true")) {
                // Extract user ID from response (simplified parsing)
                int idStart = response.indexOf("\"id\":") + 5;
                int idEnd = response.indexOf(",", idStart);
                if (idEnd == -1) idEnd = response.indexOf("}", idStart);
                currentUserId = Long.parseLong(response.substring(idStart, idEnd));
                currentUsername = username;
                
                showChatPanel();
                loadChatHistory();
            } else {
                statusLabel.setText("Login failed. Please check your credentials.");
            }
        } catch (Exception e) {
            statusLabel.setText("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Handle user registration
     */
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username and password");
            return;
        }
        
        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters");
            return;
        }
        
        try {
            String response = makeHttpRequest("POST", "/auth/register", 
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
            
            if (response.contains("\"success\":true")) {
                statusLabel.setText("Registration successful! Please login.");
                passwordField.setText("");
            } else {
                statusLabel.setText("Registration failed. Username may already exist.");
            }
        } catch (Exception e) {
            statusLabel.setText("Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Send a message to the AI
     */
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty()) return;
        
        // Add user message to chat
        addMessageToChat("You", message);
        messageField.setText("");
        
        // Show typing indicator
        addMessageToChat("AI Assistant", "Thinking...");
        
        // Send to backend
        try {
            String response = makeHttpRequest("POST", "/chat/ask", 
                "{\"userId\":" + currentUserId + ",\"message\":\"" + message + "\"}");
            
            if (response.contains("\"success\":true")) {
                // Extract AI response
                int responseStart = response.indexOf("\"aiResponse\":\"") + 14;
                int responseEnd = response.indexOf("\"", responseStart);
                String aiResponse = response.substring(responseStart, responseEnd);
                
                // Remove typing indicator and add real response
                removeLastMessage();
                addMessageToChat("AI Assistant", aiResponse);
            } else {
                removeLastMessage();
                addMessageToChat("AI Assistant", "Sorry, I encountered an error. Please try again.");
            }
        } catch (Exception e) {
            removeLastMessage();
            addMessageToChat("AI Assistant", "Connection error: " + e.getMessage());
        }
    }
    
    /**
     * Load chat history from backend
     */
    private void loadChatHistory() {
        try {
            String response = makeHttpRequest("GET", "/chat/history/" + currentUserId, null);
            
            if (response.contains("\"success\":true")) {
                // Clear current chat
                chatArea.setText("");
                
                // Parse and display history (simplified parsing)
                // In a real implementation, you'd use a proper JSON parser
                if (response.contains("\"chatHistory\":[]")) {
                    addMessageToChat("AI Assistant", "Welcome! Start a conversation by typing a message below.");
                } else {
                    addMessageToChat("AI Assistant", "Welcome back! Here's your chat history:");
                    // Note: Full JSON parsing would be needed for complete history display
                }
            }
        } catch (Exception e) {
            addMessageToChat("System", "Could not load chat history: " + e.getMessage());
        }
    }
    
    /**
     * Clear the chat
     */
    private void clearChat() {
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to clear the chat?", 
            "Clear Chat", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                makeHttpRequest("DELETE", "/chat/history/" + currentUserId, null);
                chatArea.setText("");
                addMessageToChat("AI Assistant", "Chat cleared. How can I help you today?");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error clearing chat: " + e.getMessage());
            }
        }
    }
    
    /**
     * Logout user
     */
    private void logout() {
        currentUserId = null;
        currentUsername = null;
        chatHistory.clear();
        showLoginPanel();
    }
    
    /**
     * Add a message to the chat area
     */
    private void addMessageToChat(String sender, String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String formattedMessage = String.format("[%s] %s: %s\n", timestamp, sender, message);
        chatArea.append(formattedMessage);
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
    
    /**
     * Remove the last message from chat (for typing indicator)
     */
    private void removeLastMessage() {
        String text = chatArea.getText();
        int lastNewline = text.lastIndexOf('\n');
        if (lastNewline > 0) {
            chatArea.setText(text.substring(0, lastNewline));
        }
    }
    
    /**
     * Make HTTP request to backend
     */
    private String makeHttpRequest(String method, String endpoint, String jsonData) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        connection.setRequestMethod(method);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setDoOutput(true);
        
        if (jsonData != null) {
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonData.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
        }
        
        int responseCode = connection.getResponseCode();
        InputStream inputStream = (responseCode >= 200 && responseCode < 300) 
            ? connection.getInputStream() 
            : connection.getErrorStream();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }
    
    /**
     * Inner class for chat message representation
     */
    private static class ChatMessage {
        private String userMessage;
        private String aiResponse;
        private String timestamp;
        
        public ChatMessage(String userMessage, String aiResponse, String timestamp) {
            this.userMessage = userMessage;
            this.aiResponse = aiResponse;
            this.timestamp = timestamp;
        }
        
        // Getters and setters
        public String getUserMessage() { return userMessage; }
        public String getAiResponse() { return aiResponse; }
        public String getTimestamp() { return timestamp; }
    }
    
    /**
     * Main method to start the application
     */
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Start the application
        SwingUtilities.invokeLater(() -> {
            new AIAssistantGUI().setVisible(true);
        });
    }
}
