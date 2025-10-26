import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Study Progress Panel - Charts and progress tracking with manual updates
 */
public class StudyProgressPanel extends JPanel {
    
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_PURPLE = new Color(205, 180, 219);
    private static final Color ACCENT_GREEN = new Color(144, 238, 144);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    
    private Map<String, Integer> subjectProgress;
    private Map<String, Integer> timeSpent;
    private java.util.List<ProgressEntry> progressHistory;
    private JPanel chartPanel;
    private JPanel statsPanel;
    
    public StudyProgressPanel() {
        subjectProgress = new HashMap<>();
        timeSpent = new HashMap<>();
        progressHistory = new ArrayList<>();
        initializeData();
        initializeComponents();
        setupLayout();
        loadProgressData();
    }
    
    private void initializeData() {
        // Initialize with sample data
        subjectProgress.put("Mathematics", 75);
        subjectProgress.put("Physics", 60);
        subjectProgress.put("Chemistry", 85);
        subjectProgress.put("Biology", 70);
        subjectProgress.put("English", 90);
        
        timeSpent.put("Mathematics", 120);
        timeSpent.put("Physics", 90);
        timeSpent.put("Chemistry", 150);
        timeSpent.put("Biology", 80);
        timeSpent.put("English", 60);
        
        // Add some sample history
        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            progressHistory.add(new ProgressEntry(date, 70 + (i * 2), 80 + (i * 3)));
        }
    }
    
    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        
        // Chart panel
        chartPanel = createChartPanel();
        
        // Stats panel
        statsPanel = createStatsPanel();
        
        // Update panel
        JPanel updatePanel = createUpdatePanel();
        
        add(headerPanel, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
        add(updatePanel, BorderLayout.EAST);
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
        
        JLabel titleLabel = new JLabel("📊 Study Progress");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        JLabel subtitleLabel = new JLabel("Track your learning journey and achievements");
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DARK_BG);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        panel.add(titlePanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createChartPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        panel.setLayout(new GridLayout(2, 2, 15, 15));
        
        // Progress over time chart (simplified)
        JPanel lineChartPanel = createLineChart();
        panel.add(lineChartPanel);
        
        // Subject completion chart
        JPanel barChartPanel = createBarChart();
        panel.add(barChartPanel);
        
        // Time spent pie chart
        JPanel pieChartPanel = createPieChart();
        panel.add(pieChartPanel);
        
        // Overall stats
        JPanel overallStatsPanel = createOverallStats();
        panel.add(overallStatsPanel);
        
        return panel;
    }
    
    private JPanel createLineChart() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("📈 Progress Over Time");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Simple line chart representation
        JPanel chartArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                
                // Draw axes
                g2d.setColor(TEXT_SECONDARY);
                g2d.drawLine(30, height - 30, width - 10, height - 30);
                g2d.drawLine(30, 10, 30, height - 30);
                
                // Draw line chart
                g2d.setColor(ACCENT_BLUE);
                g2d.setStroke(new BasicStroke(3));
                
                int[] values = {60, 65, 70, 75, 80, 85, 90};
                int pointCount = values.length;
                
                for (int i = 0; i < pointCount - 1; i++) {
                    int x1 = 30 + (i * (width - 40) / (pointCount - 1));
                    int y1 = height - 30 - (values[i] * (height - 40) / 100);
                    int x2 = 30 + ((i + 1) * (width - 40) / (pointCount - 1));
                    int y2 = height - 30 - (values[i + 1] * (height - 40) / 100);
                    
                    g2d.drawLine(x1, y1, x2, y2);
                    g2d.fillOval(x1 - 3, y1 - 3, 6, 6);
                }
                
                // Draw last point
                int lastX = 30 + ((pointCount - 1) * (width - 40) / (pointCount - 1));
                int lastY = height - 30 - (values[pointCount - 1] * (height - 40) / 100);
                g2d.fillOval(lastX - 3, lastY - 3, 6, 6);
            }
        };
        chartArea.setBackground(CARD_BG);
        chartArea.setPreferredSize(new Dimension(300, 200));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(chartArea, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBarChart() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("📊 Subject Completion");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Bar chart representation
        JPanel chartArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                
                String[] subjects = {"Math", "Physics", "Chem", "Bio", "Eng"};
                int[] values = {75, 60, 85, 70, 90};
                Color[] colors = {ACCENT_BLUE, ACCENT_PURPLE, ACCENT_GREEN, 
                    new Color(255, 182, 193), new Color(255, 200, 100)};
                
                int barWidth = (width - 60) / subjects.length;
                
                for (int i = 0; i < subjects.length; i++) {
                    int barHeight = (values[i] * (height - 60)) / 100;
                    int x = 30 + i * barWidth;
                    int y = height - 30 - barHeight;
                    
                    g2d.setColor(colors[i]);
                    g2d.fillRect(x, y, barWidth - 10, barHeight);
                    
                    // Draw percentage text
                    g2d.setColor(TEXT_PRIMARY);
                    g2d.setFont(new Font("Arial", Font.BOLD, 10));
                    g2d.drawString(values[i] + "%", x + 5, y - 5);
                }
            }
        };
        chartArea.setBackground(CARD_BG);
        chartArea.setPreferredSize(new Dimension(300, 200));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(chartArea, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createPieChart() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("⏰ Time Spent");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Pie chart representation
        JPanel chartArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                int centerX = width / 2;
                int centerY = height / 2;
                int radius = Math.min(width, height) / 3;
                
                String[] subjects = {"Math", "Physics", "Chem", "Bio", "Eng"};
                int[] values = {120, 90, 150, 80, 60};
                Color[] colors = {ACCENT_BLUE, ACCENT_PURPLE, ACCENT_GREEN, 
                    new Color(255, 182, 193), new Color(255, 200, 100)};
                
                int total = Arrays.stream(values).sum();
                int startAngle = 0;
                
                for (int i = 0; i < subjects.length; i++) {
                    int arcAngle = (values[i] * 360) / total;
                    
                    g2d.setColor(colors[i]);
                    g2d.fillArc(centerX - radius, centerY - radius, radius * 2, radius * 2, 
                        startAngle, arcAngle);
                    
                    startAngle += arcAngle;
                }
            }
        };
        chartArea.setBackground(CARD_BG);
        chartArea.setPreferredSize(new Dimension(200, 200));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(chartArea, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createOverallStats() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("📈 Overall Stats");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Calculate overall stats
        int totalProgress = subjectProgress.values().stream().mapToInt(Integer::intValue).sum();
        int averageProgress = totalProgress / subjectProgress.size();
        int totalTime = timeSpent.values().stream().mapToInt(Integer::intValue).sum();
        
        JPanel statsContent = new JPanel();
        statsContent.setBackground(CARD_BG);
        statsContent.setLayout(new GridLayout(3, 1, 0, 10));
        
        JLabel avgProgressLabel = new JLabel("Average Progress: " + averageProgress + "%");
        avgProgressLabel.setForeground(TEXT_PRIMARY);
        avgProgressLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel totalTimeLabel = new JLabel("Total Study Time: " + totalTime + " min");
        totalTimeLabel.setForeground(TEXT_PRIMARY);
        totalTimeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel streakLabel = new JLabel("Study Streak: 7 days 🔥");
        streakLabel.setForeground(ACCENT_BLUE);
        streakLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        statsContent.add(avgProgressLabel);
        statsContent.add(totalTimeLabel);
        statsContent.add(streakLabel);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(statsContent, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 0));
        
        // Add individual subject progress bars
        for (Map.Entry<String, Integer> entry : subjectProgress.entrySet()) {
            JPanel subjectPanel = new JPanel();
            subjectPanel.setBackground(CARD_BG);
            subjectPanel.setLayout(new BorderLayout());
            subjectPanel.setPreferredSize(new Dimension(150, 40));
            
            JLabel subjectLabel = new JLabel(entry.getKey());
            subjectLabel.setForeground(TEXT_PRIMARY);
            subjectLabel.setFont(new Font("Arial", Font.BOLD, 12));
            
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setValue(entry.getValue());
            progressBar.setStringPainted(true);
            progressBar.setString(entry.getValue() + "%");
            progressBar.setBackground(new Color(60, 60, 60));
            progressBar.setForeground(ACCENT_BLUE);
            progressBar.setBorderPainted(false);
            
            subjectPanel.add(subjectLabel, BorderLayout.NORTH);
            subjectPanel.add(progressBar, BorderLayout.SOUTH);
            
            panel.add(subjectPanel);
        }
        
        return panel;
    }
    
    private JPanel createUpdatePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setPreferredSize(new Dimension(200, 0));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("📝 Update Progress");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JPanel updateContent = new JPanel();
        updateContent.setBackground(CARD_BG);
        updateContent.setLayout(new GridLayout(0, 1, 0, 10));
        
        // Subject selection
        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setForeground(TEXT_PRIMARY);
        subjectLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JComboBox<String> subjectCombo = new JComboBox<>(subjectProgress.keySet().toArray(new String[0]));
        subjectCombo.setBackground(DARK_BG);
        subjectCombo.setForeground(TEXT_PRIMARY);
        subjectCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Progress input
        JLabel progressLabel = new JLabel("Progress (%):");
        progressLabel.setForeground(TEXT_PRIMARY);
        progressLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JSpinner progressSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        progressSpinner.setBackground(DARK_BG);
        progressSpinner.setForeground(TEXT_PRIMARY);
        progressSpinner.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Update button
        JButton updateButton = new JButton("Update");
        updateButton.setBackground(ACCENT_BLUE);
        updateButton.setForeground(TEXT_PRIMARY);
        updateButton.setFont(new Font("Arial", Font.BOLD, 12));
        updateButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        updateButton.setFocusPainted(false);
        updateButton.addActionListener(e -> {
            String subject = (String) subjectCombo.getSelectedItem();
            int progress = (Integer) progressSpinner.getValue();
            updateSubjectProgress(subject, progress);
        });
        
        updateContent.add(subjectLabel);
        updateContent.add(subjectCombo);
        updateContent.add(progressLabel);
        updateContent.add(progressSpinner);
        updateContent.add(updateButton);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(updateContent, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateSubjectProgress(String subject, int progress) {
        subjectProgress.put(subject, progress);
        progressHistory.add(new ProgressEntry(LocalDate.now(), progress, 0));
        saveProgressData();
        refreshCharts();
    }
    
    private void refreshCharts() {
        chartPanel.revalidate();
        chartPanel.repaint();
        statsPanel.revalidate();
        statsPanel.repaint();
    }
    
    private void loadProgressData() {
        try {
            File file = new File("progress.dat");
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
                subjectProgress = (Map<String, Integer>) ois.readObject();
                timeSpent = (Map<String, Integer>) ois.readObject();
                progressHistory = (java.util.List<ProgressEntry>) ois.readObject();
                ois.close();
            }
        } catch (Exception e) {
            // Use default data if loading fails
        }
    }
    
    private void saveProgressData() {
        try {
            File file = new File("progress.dat");
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(subjectProgress);
            oos.writeObject(timeSpent);
            oos.writeObject(progressHistory);
            oos.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving progress data: " + e.getMessage());
        }
    }
    
    // Progress entry class for history tracking
    private static class ProgressEntry implements Serializable {
        private LocalDate date;
        private int progress;
        private int timeSpent;
        
        public ProgressEntry(LocalDate date, int progress, int timeSpent) {
            this.date = date;
            this.progress = progress;
            this.timeSpent = timeSpent;
        }
        
        // Getters and setters
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public int getProgress() { return progress; }
        public void setProgress(int progress) { this.progress = progress; }
        public int getTimeSpent() { return timeSpent; }
        public void setTimeSpent(int timeSpent) { this.timeSpent = timeSpent; }
    }
}

