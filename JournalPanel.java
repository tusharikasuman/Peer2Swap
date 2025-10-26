import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Journal Panel - Diary section with daily entries and date management
 */
public class JournalPanel extends JPanel {
    
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_PURPLE = new Color(205, 180, 219);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    
    private JTextArea journalTextArea;
    private JLabel dateLabel;
    private JComboBox<LocalDate> dateCombo;
    private Map<LocalDate, String> journalEntries;
    private LocalDate currentDate;
    
    public JournalPanel() {
        journalEntries = new HashMap<>();
        currentDate = LocalDate.now();
        initializeComponents();
        setupLayout();
        loadJournalEntries();
        updateDateDisplay();
    }
    
    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        
        // Date navigation panel
        JPanel datePanel = createDatePanel();
        
        // Journal editor panel
        JPanel editorPanel = createEditorPanel();
        
        // Action buttons panel
        JPanel actionPanel = createActionPanel();
        
        add(headerPanel, BorderLayout.NORTH);
        add(datePanel, BorderLayout.CENTER);
        add(editorPanel, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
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
        
        JLabel titleLabel = new JLabel("📔 Study Journal");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        JLabel subtitleLabel = new JLabel("Reflect on your learning journey");
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DARK_BG);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        panel.add(titlePanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createDatePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setLayout(new BorderLayout());
        
        // Date navigation
        JPanel dateNavPanel = new JPanel();
        dateNavPanel.setBackground(CARD_BG);
        dateNavPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        JButton prevButton = new JButton("◀");
        prevButton.setBackground(ACCENT_BLUE);
        prevButton.setForeground(TEXT_PRIMARY);
        prevButton.setFont(new Font("Arial", Font.BOLD, 16));
        prevButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        prevButton.setFocusPainted(false);
        prevButton.addActionListener(e -> navigateDate(-1));
        
        JButton nextButton = new JButton("▶");
        nextButton.setBackground(ACCENT_BLUE);
        nextButton.setForeground(TEXT_PRIMARY);
        nextButton.setFont(new Font("Arial", Font.BOLD, 16));
        nextButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        nextButton.setFocusPainted(false);
        nextButton.addActionListener(e -> navigateDate(1));
        
        JButton todayButton = new JButton("Today");
        todayButton.setBackground(ACCENT_PURPLE);
        todayButton.setForeground(TEXT_PRIMARY);
        todayButton.setFont(new Font("Arial", Font.BOLD, 12));
        todayButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        todayButton.setFocusPainted(false);
        todayButton.addActionListener(e -> goToToday());
        
        dateLabel = new JLabel();
        dateLabel.setForeground(TEXT_PRIMARY);
        dateLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        dateNavPanel.add(prevButton);
        dateNavPanel.add(nextButton);
        dateNavPanel.add(todayButton);
        dateNavPanel.add(Box.createHorizontalStrut(20));
        dateNavPanel.add(dateLabel);
        
        // Date selector
        JPanel dateSelectorPanel = new JPanel();
        dateSelectorPanel.setBackground(CARD_BG);
        dateSelectorPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        JLabel dateSelectorLabel = new JLabel("Jump to date:");
        dateSelectorLabel.setForeground(TEXT_SECONDARY);
        dateSelectorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        dateCombo = new JComboBox<>();
        dateCombo.setBackground(DARK_BG);
        dateCombo.setForeground(TEXT_PRIMARY);
        dateCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        dateCombo.addActionListener(e -> {
            LocalDate selectedDate = (LocalDate) dateCombo.getSelectedItem();
            if (selectedDate != null) {
                currentDate = selectedDate;
                loadEntryForDate(currentDate);
                updateDateDisplay();
            }
        });
        
        dateSelectorPanel.add(dateSelectorLabel);
        dateSelectorPanel.add(dateCombo);
        
        panel.add(dateNavPanel, BorderLayout.WEST);
        panel.add(dateSelectorPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createEditorPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(0, 30, 20, 30));
        panel.setLayout(new BorderLayout());
        
        // Journal text area
        journalTextArea = new JTextArea();
        journalTextArea.setBackground(CARD_BG);
        journalTextArea.setForeground(TEXT_PRIMARY);
        journalTextArea.setFont(new Font("Arial", Font.PLAIN, 14));
        journalTextArea.setCaretColor(TEXT_PRIMARY);
        journalTextArea.setBorder(new EmptyBorder(20, 20, 20, 20));
        journalTextArea.setLineWrap(true);
        journalTextArea.setWrapStyleWord(true);
        
        // Add placeholder text
        journalTextArea.setText("What did you learn today? How did you feel about your studies? What challenges did you face?\n\nReflect on your learning journey...");
        journalTextArea.setForeground(TEXT_SECONDARY);
        
        // Add focus listener to clear placeholder
        journalTextArea.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (journalTextArea.getText().equals("What did you learn today? How did you feel about your studies? What challenges did you face?\n\nReflect on your learning journey...")) {
                    journalTextArea.setText("");
                    journalTextArea.setForeground(TEXT_PRIMARY);
                }
            }
            
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (journalTextArea.getText().trim().isEmpty()) {
                    journalTextArea.setText("What did you learn today? How did you feel about your studies? What challenges did you face?\n\nReflect on your learning journey...");
                    journalTextArea.setForeground(TEXT_SECONDARY);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(journalTextArea);
        scrollPane.setBackground(DARK_BG);
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createActionPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        // Save button
        JButton saveButton = new JButton("💾 Save Entry");
        saveButton.setBackground(ACCENT_BLUE);
        saveButton.setForeground(TEXT_PRIMARY);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveCurrentEntry());
        
        // Auto-save indicator
        JLabel autoSaveLabel = new JLabel("Auto-saves every 30 seconds");
        autoSaveLabel.setForeground(TEXT_SECONDARY);
        autoSaveLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Word count
        JLabel wordCountLabel = new JLabel("Words: 0");
        wordCountLabel.setForeground(TEXT_SECONDARY);
        wordCountLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Add document listener for word count
        journalTextArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateWordCount();
            }
            
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateWordCount();
            }
            
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateWordCount();
            }
            
            private void updateWordCount() {
                String text = journalTextArea.getText();
                if (text.equals("What did you learn today? How did you feel about your studies? What challenges did you face?\n\nReflect on your learning journey...")) {
                    wordCountLabel.setText("Words: 0");
                } else {
                    int wordCount = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
                    wordCountLabel.setText("Words: " + wordCount);
                }
            }
        });
        
        panel.add(saveButton);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(autoSaveLabel);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(wordCountLabel);
        
        // Start auto-save timer
        javax.swing.Timer autoSaveTimer = new javax.swing.Timer(30000, e -> saveCurrentEntry()); // Auto-save every 30 seconds
        autoSaveTimer.start();
        
        return panel;
    }
    
    private void navigateDate(int direction) {
        currentDate = currentDate.plusDays(direction);
        loadEntryForDate(currentDate);
        updateDateDisplay();
        updateDateCombo();
    }
    
    private void goToToday() {
        currentDate = LocalDate.now();
        loadEntryForDate(currentDate);
        updateDateDisplay();
        updateDateCombo();
    }
    
    private void loadEntryForDate(LocalDate date) {
        String entry = journalEntries.get(date);
        if (entry != null) {
            journalTextArea.setText(entry);
            journalTextArea.setForeground(TEXT_PRIMARY);
        } else {
            journalTextArea.setText("What did you learn today? How did you feel about your studies? What challenges did you face?\n\nReflect on your learning journey...");
            journalTextArea.setForeground(TEXT_SECONDARY);
        }
    }
    
    private void updateDateDisplay() {
        String formattedDate = currentDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"));
        dateLabel.setText(formattedDate);
        
        // Add entry indicator
        if (journalEntries.containsKey(currentDate)) {
            dateLabel.setText(formattedDate + " ✓");
            dateLabel.setForeground(ACCENT_BLUE);
        } else {
            dateLabel.setForeground(TEXT_PRIMARY);
        }
    }
    
    private void updateDateCombo() {
        dateCombo.removeAllItems();
        
        // Add dates from the last 30 days
        for (int i = 0; i < 30; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            dateCombo.addItem(date);
        }
        
        dateCombo.setSelectedItem(currentDate);
    }
    
    private void saveCurrentEntry() {
        String text = journalTextArea.getText();
        if (!text.equals("What did you learn today? How did you feel about your studies? What challenges did you face?\n\nReflect on your learning journey...") && !text.trim().isEmpty()) {
            journalEntries.put(currentDate, text);
            saveJournalEntries();
            updateDateDisplay();
        }
    }
    
    private void loadJournalEntries() {
        try {
            File file = new File("journal.dat");
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
                journalEntries = (Map<LocalDate, String>) ois.readObject();
                ois.close();
            }
        } catch (Exception e) {
            journalEntries = new HashMap<>();
        }
        
        updateDateCombo();
    }
    
    private void saveJournalEntries() {
        try {
            File file = new File("journal.dat");
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(journalEntries);
            oos.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving journal entries: " + e.getMessage());
        }
    }
    
    public void refreshEntries() {
        loadJournalEntries();
        loadEntryForDate(currentDate);
        updateDateDisplay();
    }
}

