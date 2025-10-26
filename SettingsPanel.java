import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.prefs.Preferences;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Settings Panel - Theme toggle, user preferences, and data management
 */
public class SettingsPanel extends JPanel {

    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_PURPLE = new Color(205, 180, 219);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);

    private JTextField usernameField;
    private JComboBox<String> themeCombo;
    private JComboBox<String> colorCombo;
    private JCheckBox autoSaveCheckBox;
    private JCheckBox notificationsCheckBox;
    private JSlider fontSizeSlider;
    private JLabel fontSizeLabel;

    private Preferences prefs;

    public SettingsPanel() {
        prefs = Preferences.userNodeForPackage(this.getClass());
        initializeComponents();
        loadSettings();
    }

    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
        add(createActionPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(20, 30, 10, 30));

        JLabel titleLabel = new JLabel("⚙️ Settings");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel subtitleLabel = new JLabel("Customize your study experience");
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DARK_BG);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        panel.add(titlePanel, BorderLayout.WEST);
        return panel;
    }

    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        panel.add(createUserPreferencesCard());
        panel.add(createAppearanceCard());
        panel.add(createApplicationCard());
        panel.add(createDataManagementCard());

        return panel;
    }

    private JPanel createUserPreferencesCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("👤 User Preferences");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JPanel content = new JPanel(new GridLayout(0, 1, 0, 10));
        content.setBackground(CARD_BG);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(TEXT_PRIMARY);
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        usernameField = new JTextField();
        usernameField.setBackground(DARK_BG);
        usernameField.setForeground(TEXT_PRIMARY);
        usernameField.setBorder(new EmptyBorder(8, 10, 8, 10));
        usernameField.setCaretColor(TEXT_PRIMARY);

        autoSaveCheckBox = new JCheckBox("Enable Auto-save");
        autoSaveCheckBox.setBackground(CARD_BG);
        autoSaveCheckBox.setForeground(TEXT_PRIMARY);
        autoSaveCheckBox.setFocusPainted(false);

        notificationsCheckBox = new JCheckBox("Enable Notifications");
        notificationsCheckBox.setBackground(CARD_BG);
        notificationsCheckBox.setForeground(TEXT_PRIMARY);
        notificationsCheckBox.setFocusPainted(false);

        content.add(usernameLabel);
        content.add(usernameField);
        content.add(autoSaveCheckBox);
        content.add(notificationsCheckBox);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createAppearanceCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🎨 Appearance");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JPanel content = new JPanel(new GridLayout(0, 1, 0, 10));
        content.setBackground(CARD_BG);

        JLabel themeLabel = new JLabel("Theme:");
        themeLabel.setForeground(TEXT_PRIMARY);
        themeCombo = new JComboBox<>(new String[]{"Dark", "Light", "Auto"});

        JLabel colorLabel = new JLabel("Color Scheme:");
        colorLabel.setForeground(TEXT_PRIMARY);
        colorCombo = new JComboBox<>(new String[]{"Blue", "Purple", "Green", "Orange", "Pink"});

        JLabel fontLabel = new JLabel("Font Size:");
        fontLabel.setForeground(TEXT_PRIMARY);

        fontSizeSlider = new JSlider(10, 20, 14);
        fontSizeSlider.setPaintTicks(true);
        fontSizeSlider.setPaintLabels(true);
        fontSizeSlider.setMajorTickSpacing(2);

        fontSizeLabel = new JLabel("14px");
        fontSizeLabel.setForeground(TEXT_SECONDARY);
        fontSizeSlider.addChangeListener(e -> updateFontSizeLabel());

        content.add(themeLabel);
        content.add(themeCombo);
        content.add(colorLabel);
        content.add(colorCombo);
        content.add(fontLabel);
        content.add(fontSizeSlider);
        content.add(fontSizeLabel);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createApplicationCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🔧 Application");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JPanel content = new JPanel(new GridLayout(0, 1, 0, 10));
        content.setBackground(CARD_BG);

        JLabel versionLabel = new JLabel("Version: 1.0.0");
        versionLabel.setForeground(TEXT_SECONDARY);
        JLabel buildLabel = new JLabel("Build: 2024.10.25");
        buildLabel.setForeground(TEXT_SECONDARY);
        JLabel authorLabel = new JLabel("Author: Study Progress Tracker");
        authorLabel.setForeground(TEXT_SECONDARY);

        JButton exportButton = new JButton("📤 Export Data");
        exportButton.addActionListener(e -> exportData());

        JButton importButton = new JButton("📥 Import Data");
        importButton.addActionListener(e -> importData());

        content.add(versionLabel);
        content.add(buildLabel);
        content.add(authorLabel);
        content.add(exportButton);
        content.add(importButton);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDataManagementCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🗄️ Data Management");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JPanel content = new JPanel(new GridLayout(0, 1, 0, 10));
        content.setBackground(CARD_BG);

        JButton resetButton = new JButton("🔄 Reset All Data");
        resetButton.addActionListener(e -> resetAllData());

        JButton clearCacheButton = new JButton("🧹 Clear Cache");
        clearCacheButton.addActionListener(e -> clearCache());

        content.add(resetButton);
        content.add(clearCacheButton);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(15, 30, 15, 30));

        JButton saveButton = new JButton("💾 Save Settings");
        saveButton.addActionListener(e -> saveSettings());

        panel.add(saveButton);
        return panel;
    }

    private void updateFontSizeLabel() {
        fontSizeLabel.setText(fontSizeSlider.getValue() + "px");
    }

    private void loadSettings() {
        fontSizeSlider.setValue(14);
        updateFontSizeLabel();
    }

    private void saveSettings() {
        JOptionPane.showMessageDialog(this, "Settings saved!");
    }

    private void exportData() { JOptionPane.showMessageDialog(this, "Export data"); }
    private void importData() { JOptionPane.showMessageDialog(this, "Import data"); }
    private void resetAllData() { JOptionPane.showMessageDialog(this, "Reset all data"); }
    private void clearCache() { JOptionPane.showMessageDialog(this, "Cache cleared"); }

    // Test main
    public static void main(String[] args) {
        JFrame frame = new JFrame("Settings Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.add(new SettingsPanel());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
