import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Chat Room Panel - Local chat functionality with usernames and timestamps
 */
public class ChatRoomPanel extends JPanel {
    
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_PURPLE = new Color(205, 180, 219);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    
    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField usernameField;
    private JButton sendButton;
    private List<ChatMessage> chatHistory;
    private String currentUser = "Student";
    private Timer autoScrollTimer;
    
    public ChatRoomPanel() {
        chatHistory = new ArrayList<>();
        initializeComponents();
        setupLayout();
        loadChatHistory();
        startAutoScroll();
    }
    
    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        
        // Chat area
        JPanel chatPanel = createChatPanel();
        
        // Input panel
        JPanel inputPanel = createInputPanel();
        
        // User info panel
        JPanel userPanel = createUserPanel();
        
        add(headerPanel, BorderLayout.NORTH);
        add(chatPanel, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
        add(userPanel, BorderLayout.EAST);
    }
    
    private void setupLayout() {
        // Layout is already set up in initializeComponents()
        // This method is kept for consistency with other panels
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(20, 30, 10, 30));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("💬 Study Chat Room");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        JLabel subtitleLabel = new JLabel("Connect with fellow students and share knowledge");
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DARK_BG);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        panel.add(titlePanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createChatPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(10, 30, 10, 30));
        panel.setLayout(new BorderLayout());
        
        // Chat area
        chatArea = new JTextArea();
        chatArea.setBackground(CARD_BG);
        chatArea.setForeground(TEXT_PRIMARY);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14));
        chatArea.setEditable(false);
        chatArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        
        // Add welcome message
        chatArea.append("Welcome to the Study Chat Room! 💬\n");
        chatArea.append("Share your thoughts, ask questions, and connect with fellow students.\n\n");
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBackground(DARK_BG);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));
        panel.setLayout(new BorderLayout(10, 0));
        
        // Message input field
        messageField = new JTextField();
        messageField.setBackground(DARK_BG);
        messageField.setForeground(TEXT_PRIMARY);
        messageField.setFont(new Font("Arial", Font.PLAIN, 14));
        messageField.setBorder(new EmptyBorder(10, 15, 10, 15));
        messageField.setCaretColor(TEXT_PRIMARY);
        messageField.addActionListener(e -> sendMessage());
        
        // Send button
        sendButton = new JButton("Send");
        sendButton.setBackground(ACCENT_BLUE);
        sendButton.setForeground(TEXT_PRIMARY);
        sendButton.setFont(new Font("Arial", Font.BOLD, 14));
        sendButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        sendButton.setFocusPainted(false);
        sendButton.addActionListener(e -> sendMessage());
        
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createUserPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setPreferredSize(new Dimension(200, 0));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("👤 User Info");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Username input
        JLabel usernameLabel = new JLabel("Your Name:");
        usernameLabel.setForeground(TEXT_PRIMARY);
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        usernameField = new JTextField(currentUser);
        usernameField.setBackground(DARK_BG);
        usernameField.setForeground(TEXT_PRIMARY);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 12));
        usernameField.setBorder(new EmptyBorder(8, 10, 8, 10));
        usernameField.setCaretColor(TEXT_PRIMARY);
        usernameField.addActionListener(e -> updateUsername());
        
        // Update button
        JButton updateButton = new JButton("Update");
        updateButton.setBackground(ACCENT_PURPLE);
        updateButton.setForeground(TEXT_PRIMARY);
        updateButton.setFont(new Font("Arial", Font.BOLD, 12));
        updateButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        updateButton.setFocusPainted(false);
        updateButton.addActionListener(e -> updateUsername());
        
        // Online users (simulated)
        JLabel onlineLabel = new JLabel("Online Users:");
        onlineLabel.setForeground(TEXT_PRIMARY);
        onlineLabel.setFont(new Font("Arial", Font.BOLD, 12));
        onlineLabel.setBorder(new EmptyBorder(20, 0, 10, 0));
        
        JList<String> onlineUsersList = new JList<>(new String[]{
            "Student", "StudyBuddy", "MathWiz", "ScienceGeek", "BookWorm"
        });
        onlineUsersList.setBackground(CARD_BG);
        onlineUsersList.setForeground(TEXT_PRIMARY);
        onlineUsersList.setFont(new Font("Arial", Font.PLAIN, 12));
        onlineUsersList.setSelectionBackground(ACCENT_BLUE);
        onlineUsersList.setSelectionForeground(TEXT_PRIMARY);
        onlineUsersList.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JScrollPane usersScrollPane = new JScrollPane(onlineUsersList);
        usersScrollPane.setBackground(CARD_BG);
        usersScrollPane.setBorder(null);
        usersScrollPane.setPreferredSize(new Dimension(0, 150));
        
        // Chat controls
        JPanel controlsPanel = new JPanel();
        controlsPanel.setBackground(CARD_BG);
        controlsPanel.setLayout(new GridLayout(0, 1, 0, 10));
        
        JButton clearButton = new JButton("🗑️ Clear Chat");
        clearButton.setBackground(new Color(255, 100, 100));
        clearButton.setForeground(TEXT_PRIMARY);
        clearButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> clearChat());
        
        JButton saveButton = new JButton("💾 Save Chat");
        saveButton.setBackground(ACCENT_BLUE);
        saveButton.setForeground(TEXT_PRIMARY);
        saveButton.setFont(new Font("Arial", Font.BOLD, 12));
        saveButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveChatHistory());
        
        controlsPanel.add(usernameLabel);
        controlsPanel.add(usernameField);
        controlsPanel.add(updateButton);
        controlsPanel.add(onlineLabel);
        controlsPanel.add(usersScrollPane);
        controlsPanel.add(clearButton);
        controlsPanel.add(saveButton);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(controlsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            ChatMessage chatMessage = new ChatMessage(currentUser, message, LocalDateTime.now());
            chatHistory.add(chatMessage);
            
            // Display message in chat area
            String timestamp = chatMessage.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm"));
            chatArea.append("[" + timestamp + "] " + chatMessage.getUsername() + ": " + chatMessage.getMessage() + "\n");
            
            messageField.setText("");
            scrollToBottom();
            saveChatHistory();
        }
    }
    
    private void updateUsername() {
        String newUsername = usernameField.getText().trim();
        if (!newUsername.isEmpty()) {
            currentUser = newUsername;
            JOptionPane.showMessageDialog(this, "Username updated to: " + currentUser);
        }
    }
    
    private void clearChat() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to clear the chat history?",
            "Clear Chat",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            chatArea.setText("Welcome to the Study Chat Room! 💬\n");
            chatArea.append("Share your thoughts, ask questions, and connect with fellow students.\n\n");
            chatHistory.clear();
            saveChatHistory();
        }
    }
    
    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = ((JScrollPane) chatArea.getParent().getParent()).getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    private void startAutoScroll() {
        autoScrollTimer = new Timer(1000, e -> {
            // Auto-scroll to bottom if user is near the bottom
            JScrollBar vertical = ((JScrollPane) chatArea.getParent().getParent()).getVerticalScrollBar();
            if (vertical.getValue() >= vertical.getMaximum() - vertical.getVisibleAmount() - 50) {
                scrollToBottom();
            }
        });
        autoScrollTimer.start();
    }
    
    private void loadChatHistory() {
        try {
            File file = new File("chat.dat");
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
                chatHistory = (List<ChatMessage>) ois.readObject();
                ois.close();
                
                // Display chat history
                for (ChatMessage message : chatHistory) {
                    String timestamp = message.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm"));
                    chatArea.append("[" + timestamp + "] " + message.getUsername() + ": " + message.getMessage() + "\n");
                }
            }
        } catch (Exception e) {
            chatHistory = new ArrayList<>();
        }
    }
    
    private void saveChatHistory() {
        try {
            File file = new File("chat.dat");
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(chatHistory);
            oos.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving chat history: " + e.getMessage());
        }
    }
    
    // Chat message class
    private static class ChatMessage implements Serializable {
        private String username;
        private String message;
        private LocalDateTime timestamp;
        
        public ChatMessage(String username, String message, LocalDateTime timestamp) {
            this.username = username;
            this.message = message;
            this.timestamp = timestamp;
        }
        
        // Getters
        public String getUsername() { return username; }
        public String getMessage() { return message; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }
}

