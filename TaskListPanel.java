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
 * Task List Panel - Add/remove tasks with checkboxes and completion tracking
 */
public class TaskListPanel extends JPanel {
    
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_GREEN = new Color(144, 238, 144);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    
    private JList<TaskItem> taskList;
    private DefaultListModel<TaskItem> taskListModel;
    private JTextField newTaskField;
    private JComboBox<String> priorityCombo;
    private List<TaskItem> tasks;
    private JLabel completionStats;
    
    public TaskListPanel() {
        tasks = new ArrayList<>();
        initializeComponents();
        setupLayout();
        loadTasks();
        updateStats();
    }
    
    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        
        // Task input panel
        JPanel inputPanel = createInputPanel();
        
        // Task list panel
        JPanel listPanel = createTaskListPanel();
        
        // Stats panel
        JPanel statsPanel = createStatsPanel();
        
        add(headerPanel, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.CENTER);
        add(listPanel, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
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
        
        JLabel titleLabel = new JLabel("✅ Task List");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        JLabel subtitleLabel = new JLabel("Stay organized and track your progress");
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DARK_BG);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        panel.add(titlePanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setLayout(new BorderLayout(10, 0));
        
        // Task input field
        newTaskField = new JTextField();
        newTaskField.setBackground(DARK_BG);
        newTaskField.setForeground(TEXT_PRIMARY);
        newTaskField.setFont(new Font("Arial", Font.PLAIN, 14));
        newTaskField.setBorder(new EmptyBorder(10, 15, 10, 15));
        newTaskField.setCaretColor(TEXT_PRIMARY);
        newTaskField.addActionListener(e -> addTask());
        
        // Priority combo
        priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        priorityCombo.setBackground(CARD_BG);
        priorityCombo.setForeground(TEXT_PRIMARY);
        priorityCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        priorityCombo.setPreferredSize(new Dimension(100, 0));
        
        // Add button
        JButton addButton = new JButton("+ Add Task");
        addButton.setBackground(ACCENT_BLUE);
        addButton.setForeground(TEXT_PRIMARY);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.setBorder(new EmptyBorder(10, 20, 10, 20));
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> addTask());
        
        panel.add(newTaskField, BorderLayout.CENTER);
        panel.add(priorityCombo, BorderLayout.EAST);
        panel.add(addButton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createTaskListPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(0, 30, 20, 30));
        panel.setLayout(new BorderLayout());
        
        // Task list
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setBackground(DARK_BG);
        taskList.setForeground(TEXT_PRIMARY);
        taskList.setSelectionBackground(ACCENT_BLUE);
        taskList.setSelectionForeground(TEXT_PRIMARY);
        taskList.setFont(new Font("Arial", Font.PLAIN, 14));
        taskList.setBorder(new EmptyBorder(5, 5, 5, 5));
        taskList.setCellRenderer(new TaskListCellRenderer());
        
        // Add selection listener
        taskList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                TaskItem selectedTask = taskList.getSelectedValue();
                if (selectedTask != null) {
                    toggleTaskCompletion(selectedTask);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBackground(DARK_BG);
        scrollPane.setBorder(null);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 0));
        
        completionStats = new JLabel();
        completionStats.setForeground(TEXT_PRIMARY);
        completionStats.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton clearCompletedButton = new JButton("🗑️ Clear Completed");
        clearCompletedButton.setBackground(new Color(255, 100, 100));
        clearCompletedButton.setForeground(TEXT_PRIMARY);
        clearCompletedButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearCompletedButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        clearCompletedButton.setFocusPainted(false);
        clearCompletedButton.addActionListener(e -> clearCompletedTasks());
        
        panel.add(completionStats);
        panel.add(clearCompletedButton);
        
        return panel;
    }
    
    private void addTask() {
        String taskText = newTaskField.getText().trim();
        if (!taskText.isEmpty()) {
            String priority = (String) priorityCombo.getSelectedItem();
            TaskItem task = new TaskItem(taskText, priority, false, LocalDateTime.now());
            tasks.add(task);
            taskListModel.addElement(task);
            newTaskField.setText("");
            updateStats();
            saveTasks();
        }
    }
    
    private void toggleTaskCompletion(TaskItem task) {
        task.setCompleted(!task.isCompleted());
        taskList.repaint();
        updateStats();
        saveTasks();
    }
    
    private void clearCompletedTasks() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to clear all completed tasks?",
            "Clear Completed Tasks",
            JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            tasks.removeIf(TaskItem::isCompleted);
            taskListModel.clear();
            for (TaskItem task : tasks) {
                taskListModel.addElement(task);
            }
            updateStats();
            saveTasks();
        }
    }
    
    private void updateStats() {
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(TaskItem::isCompleted).count();
        int percentage = total > 0 ? (completed * 100) / total : 0;
        
        completionStats.setText(String.format("📊 Progress: %d/%d tasks completed (%d%%)", 
            completed, total, percentage));
    }
    
    private void loadTasks() {
        try {
            File file = new File("tasks.dat");
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
                tasks = (List<TaskItem>) ois.readObject();
                ois.close();
                
                taskListModel.clear();
                for (TaskItem task : tasks) {
                    taskListModel.addElement(task);
                }
            }
        } catch (Exception e) {
            tasks = new ArrayList<>();
        }
    }
    
    private void saveTasks() {
        try {
            File file = new File("tasks.dat");
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(tasks);
            oos.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving tasks: " + e.getMessage());
        }
    }
    
    // Task item class
    private static class TaskItem implements Serializable {
        private String text;
        private String priority;
        private boolean completed;
        private LocalDateTime createdAt;
        
        public TaskItem(String text, String priority, boolean completed, LocalDateTime createdAt) {
            this.text = text;
            this.priority = priority;
            this.completed = completed;
            this.createdAt = createdAt;
        }
        
        // Getters and setters
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        @Override
        public String toString() {
            return text;
        }
    }
    
    // Custom cell renderer for task list
    private class TaskListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof TaskItem) {
                TaskItem task = (TaskItem) value;
                
                // Set text with completion status
                String displayText = (task.isCompleted() ? "✅ " : "⏳ ") + task.getText();
                setText(displayText);
                
                // Set color based on completion and priority
                if (task.isCompleted()) {
                    setForeground(new Color(150, 150, 150));
                    setFont(new Font("Arial", Font.ITALIC, 14));
                } else {
                    setForeground(TEXT_PRIMARY);
                    setFont(new Font("Arial", Font.PLAIN, 14));
                }
                
                // Add priority indicator
                if (!task.isCompleted()) {
                    Color priorityColor = getPriorityColor(task.getPriority());
                    setForeground(priorityColor);
                }
            }
            
            return this;
        }
        
        private Color getPriorityColor(String priority) {
            switch (priority) {
                case "High": return new Color(255, 100, 100);
                case "Medium": return new Color(255, 200, 100);
                case "Low": return ACCENT_GREEN;
                default: return TEXT_PRIMARY;
            }
        }
    }
}

