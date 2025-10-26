import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Notes Panel - Rich text editor for notes with save/load functionality
 */
public class NotesPanel extends JPanel {
    
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    
    private JEditorPane editor;
    private JList<String> notesList;
    private DefaultListModel<String> notesListModel;
    private JTextField titleField;
    private List<Note> notes;
    private Note currentNote;
    
    public NotesPanel() {
        notes = new ArrayList<>();
        initializeComponents();
        setupLayout();
        loadNotes();
    }
    
    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());
        
        // Notes list panel
        JPanel listPanel = createNotesListPanel();
        
        // Editor panel
        JPanel editorPanel = createEditorPanel();
        
        // Toolbar
        JPanel toolbar = createToolbar();
        
        add(listPanel, BorderLayout.WEST);
        add(editorPanel, BorderLayout.CENTER);
        add(toolbar, BorderLayout.NORTH);
    }
    
    private void setupLayout() {
        // Layout is already set up in initializeComponents()
        // This method is kept for consistency with other panels
    }
    
    private JPanel createNotesListPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("📝 My Notes");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Notes list
        notesListModel = new DefaultListModel<>();
        notesList = new JList<>(notesListModel);
        notesList.setBackground(CARD_BG);
        notesList.setForeground(TEXT_PRIMARY);
        notesList.setSelectionBackground(ACCENT_BLUE);
        notesList.setSelectionForeground(TEXT_PRIMARY);
        notesList.setFont(new Font("Arial", Font.PLAIN, 14));
        notesList.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        // Add selection listener
        notesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedNote();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(notesList);
        scrollPane.setBackground(CARD_BG);
        scrollPane.setBorder(null);
        
        // New note button
        JButton newNoteButton = new JButton("+ New Note");
        newNoteButton.setBackground(ACCENT_BLUE);
        newNoteButton.setForeground(TEXT_PRIMARY);
        newNoteButton.setFont(new Font("Arial", Font.BOLD, 14));
        newNoteButton.setBorder(new EmptyBorder(10, 15, 10, 15));
        newNoteButton.setFocusPainted(false);
        newNoteButton.addActionListener(e -> createNewNote());
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(newNoteButton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createEditorPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        // Title field
        titleField = new JTextField();
        titleField.setBackground(CARD_BG);
        titleField.setForeground(TEXT_PRIMARY);
        titleField.setFont(new Font("Arial", Font.BOLD, 20));
        titleField.setBorder(new EmptyBorder(10, 15, 10, 15));
        titleField.setCaretColor(TEXT_PRIMARY);
        
        // Editor
        editor = new JEditorPane();
        editor.setBackground(CARD_BG);
        editor.setForeground(TEXT_PRIMARY);
        editor.setFont(new Font("Arial", Font.PLAIN, 14));
        editor.setCaretColor(TEXT_PRIMARY);
        editor.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Add document listener to auto-save
        editor.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                autoSave();
            }
            
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                autoSave();
            }
            
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                autoSave();
            }
        });
        
        JScrollPane editorScrollPane = new JScrollPane(editor);
        editorScrollPane.setBackground(CARD_BG);
        editorScrollPane.setBorder(null);
        
        panel.add(titleField, BorderLayout.NORTH);
        panel.add(editorScrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createToolbar() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        // Format buttons
        JButton boldButton = createFormatButton("B", "Bold");
        JButton italicButton = createFormatButton("I", "Italic");
        JButton underlineButton = createFormatButton("U", "Underline");
        
        // Save button
        JButton saveButton = new JButton("💾 Save");
        saveButton.setBackground(ACCENT_BLUE);
        saveButton.setForeground(TEXT_PRIMARY);
        saveButton.setFont(new Font("Arial", Font.BOLD, 12));
        saveButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> saveCurrentNote());
        
        // Delete button
        JButton deleteButton = new JButton("🗑️ Delete");
        deleteButton.setBackground(new Color(255, 100, 100));
        deleteButton.setForeground(TEXT_PRIMARY);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
        deleteButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> deleteCurrentNote());
        
        panel.add(boldButton);
        panel.add(italicButton);
        panel.add(underlineButton);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(saveButton);
        panel.add(deleteButton);
        
        return panel;
    }
    
    private JButton createFormatButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setBackground(CARD_BG);
        button.setForeground(TEXT_PRIMARY);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
        button.setFocusPainted(false);
        button.setToolTipText(tooltip);
        button.addActionListener(e -> applyFormatting(text));
        return button;
    }
    
    private void applyFormatting(String format) {
        StyledDocument doc = (StyledDocument) editor.getDocument();
        int start = editor.getSelectionStart();
        int end = editor.getSelectionEnd();
        
        if (start == end) return; // No selection
        
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        
        switch (format) {
            case "B":
                StyleConstants.setBold(attrs, true);
                break;
            case "I":
                StyleConstants.setItalic(attrs, true);
                break;
            case "U":
                StyleConstants.setUnderline(attrs, true);
                break;
        }
        
        doc.setCharacterAttributes(start, end - start, attrs, false);
    }
    
    private void createNewNote() {
        currentNote = new Note("Untitled Note", "", LocalDateTime.now());
        notes.add(currentNote);
        updateNotesList();
        loadNote(currentNote);
    }
    
    private void loadSelectedNote() {
        int selectedIndex = notesList.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < notes.size()) {
            currentNote = notes.get(selectedIndex);
            loadNote(currentNote);
        }
    }
    
    private void loadNote(Note note) {
        titleField.setText(note.getTitle());
        editor.setText(note.getContent());
        currentNote = note;
    }
    
    private void saveCurrentNote() {
        if (currentNote != null) {
            currentNote.setTitle(titleField.getText());
            currentNote.setContent(editor.getText());
            currentNote.setLastModified(LocalDateTime.now());
            updateNotesList();
            saveNotes();
        }
    }
    
    private void deleteCurrentNote() {
        if (currentNote != null) {
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this note?",
                "Delete Note",
                JOptionPane.YES_NO_OPTION
            );
            
            if (result == JOptionPane.YES_OPTION) {
                notes.remove(currentNote);
                updateNotesList();
                currentNote = null;
                titleField.setText("");
                editor.setText("");
                saveNotes();
            }
        }
    }
    
    private void autoSave() {
        if (currentNote != null) {
            currentNote.setTitle(titleField.getText());
            currentNote.setContent(editor.getText());
            currentNote.setLastModified(LocalDateTime.now());
        }
    }
    
    private void updateNotesList() {
        notesListModel.clear();
        for (Note note : notes) {
            String displayText = note.getTitle() + " (" + 
                note.getLastModified().format(DateTimeFormatter.ofPattern("MMM dd")) + ")";
            notesListModel.addElement(displayText);
        }
    }
    
    private void loadNotes() {
        // Load notes from file (simplified - in real app, use proper serialization)
        try {
            File file = new File("notes.dat");
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
                notes = (List<Note>) ois.readObject();
                ois.close();
                updateNotesList();
            }
        } catch (Exception e) {
            // If loading fails, start with empty list
            notes = new ArrayList<>();
        }
    }
    
    private void saveNotes() {
        try {
            File file = new File("notes.dat");
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(notes);
            oos.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving notes: " + e.getMessage());
        }
    }
    
    // Note class for storing note data
    private static class Note implements Serializable {
        private String title;
        private String content;
        private LocalDateTime lastModified;
        
        public Note(String title, String content, LocalDateTime lastModified) {
            this.title = title;
            this.content = content;
            this.lastModified = lastModified;
        }
        
        // Getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public LocalDateTime getLastModified() { return lastModified; }
        public void setLastModified(LocalDateTime lastModified) { this.lastModified = lastModified; }
    }
}

