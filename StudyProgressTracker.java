import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Study Progress Tracker - A Notion-inspired desktop application
 * Main application class with dark theme sidebar and CardLayout
 */
public class StudyProgressTracker extends JFrame {
    
    // Color scheme inspired by Notion
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color SIDEBAR_BG = new Color(35, 35, 35);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_PURPLE = new Color(205, 180, 219);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    private static final Color HOVER_BG = new Color(55, 55, 55);
    
    // Components
    private JPanel sidebar;
    private JPanel mainContent;
    private CardLayout cardLayout;
    private String currentUser = "Student";
    
    // Sidebar buttons
    private List<SidebarButton> sidebarButtons;
    
    // Panels
    private HomePanel homePanel;
    private NotesPanel notesPanel;
    private TaskListPanel taskListPanel;
    private StudyProgressPanel studyProgressPanel;
    private JournalPanel journalPanel;
    private ChatRoomPanel chatRoomPanel;
    private SettingsPanel settingsPanel;
    
    public StudyProgressTracker() {
        initializeUI();
        setupSidebar();
        setupMainContent();
        setupLayout();
        applyDarkTheme();
    }
    
    private void initializeUI() {
        setTitle("Study Progress Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Set application icon
        try {
            setIconImage(createIcon());
        } catch (Exception e) {
            // Use default icon if custom icon fails
        }
    }
    
    private Image createIcon() {
        // Create a simple icon
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(ACCENT_BLUE);
        g2d.fillRoundRect(4, 4, 24, 24, 8, 8);
        g2d.setColor(TEXT_PRIMARY);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("S", 10, 20);
        g2d.dispose();
        return icon;
    }
    
    private void setupSidebar() {
        sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        
        // App title
        JLabel titleLabel = new JLabel("Study Tracker");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(0, 0, 30, 0));
        sidebar.add(titleLabel);
        
        // Sidebar buttons
        sidebarButtons = new ArrayList<>();
        String[] buttonTexts = {"Home", "Notes", "Task List", "Study Progress", "Journal", "Chat Room", "Settings"};
        String[] buttonIcons = {"🏠", "📒", "✅", "📊", "📔", "💬", "⚙️"};
        
        for (int i = 0; i < buttonTexts.length; i++) {
            SidebarButton button = new SidebarButton(buttonTexts[i], buttonIcons[i]);
            button.addActionListener(new SidebarButtonListener(buttonTexts[i]));
            sidebarButtons.add(button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));
        }
        
        // Add some spacing at the bottom
        sidebar.add(Box.createVerticalGlue());
        
        // User info at bottom
        JPanel userPanel = new JPanel();
        userPanel.setBackground(SIDEBAR_BG);
        userPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        userPanel.setLayout(new BorderLayout());
        
        JLabel userLabel = new JLabel("👤 " + currentUser);
        userLabel.setForeground(TEXT_SECONDARY);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userPanel.add(userLabel, BorderLayout.WEST);
        
        sidebar.add(userPanel);
    }
    
    private void setupMainContent() {
        mainContent = new JPanel();
        cardLayout = new CardLayout();
        mainContent.setLayout(cardLayout);
        mainContent.setBackground(DARK_BG);
        
        // Initialize all panels
        homePanel = new HomePanel();
        notesPanel = new NotesPanel();
        taskListPanel = new TaskListPanel();
        studyProgressPanel = new StudyProgressPanel();
        journalPanel = new JournalPanel();
        chatRoomPanel = new ChatRoomPanel();
        settingsPanel = new SettingsPanel();
        
        // Add panels to card layout
        mainContent.add(homePanel, "Home");
        mainContent.add(notesPanel, "Notes");
        mainContent.add(taskListPanel, "Task List");
        mainContent.add(studyProgressPanel, "Study Progress");
        mainContent.add(journalPanel, "Journal");
        mainContent.add(chatRoomPanel, "Chat Room");
        mainContent.add(settingsPanel, "Settings");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(mainContent, BorderLayout.CENTER);
        
        // Show home panel by default
        cardLayout.show(mainContent, "Home");
        sidebarButtons.get(0).setSelected(true);
    }
    
    private void applyDarkTheme() {
        UIManager.put("control", DARK_BG);
        UIManager.put("info", DARK_BG);
        UIManager.put("nimbusBase", ACCENT_BLUE);
        UIManager.put("nimbusAlertYellow", ACCENT_PURPLE);
        UIManager.put("nimbusDisabledText", TEXT_SECONDARY);
        UIManager.put("nimbusFocus", ACCENT_BLUE);
        UIManager.put("nimbusLightBackground", CARD_BG);
        UIManager.put("nimbusOrange", ACCENT_PURPLE);
        UIManager.put("nimbusRed", new Color(255, 100, 100));
        UIManager.put("nimbusSelectedText", TEXT_PRIMARY);
        UIManager.put("nimbusSelectionBackground", ACCENT_BLUE);
        UIManager.put("text", TEXT_PRIMARY);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel if system look and feel fails
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
    
    // Sidebar button class
    class SidebarButton extends JButton {
        private boolean selected = false;
        
        public SidebarButton(String text, String icon) {
            super(icon + "  " + text);
            setBackground(SIDEBAR_BG);
            setForeground(TEXT_SECONDARY);
            setFont(new Font("Arial", Font.PLAIN, 14));
            setBorder(new EmptyBorder(12, 20, 12, 20));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(true);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            
            // Add hover effects
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!selected) {
                        setBackground(HOVER_BG);
                        setForeground(TEXT_PRIMARY);
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!selected) {
                        setBackground(SIDEBAR_BG);
                        setForeground(TEXT_SECONDARY);
                    }
                }
            });
        }
        
        public void setSelected(boolean selected) {
            this.selected = selected;
            if (selected) {
                setBackground(ACCENT_BLUE);
                setForeground(TEXT_PRIMARY);
            } else {
                setBackground(SIDEBAR_BG);
                setForeground(TEXT_SECONDARY);
            }
        }
    }
    
    // Sidebar button listener
    class SidebarButtonListener implements ActionListener {
        private String panelName;
        
        public SidebarButtonListener(String panelName) {
            this.panelName = panelName;
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            // Update button states
            for (SidebarButton button : sidebarButtons) {
                button.setSelected(false);
            }
            ((SidebarButton) e.getSource()).setSelected(true);
            
            // Switch to selected panel
            cardLayout.show(mainContent, panelName);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new StudyProgressTracker().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error starting application: " + e.getMessage());
            }
        });
    }
}
