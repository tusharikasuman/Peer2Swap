import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Home Panel - Dashboard with welcome message, quotes, and progress summary
 */
public class HomePanel extends JPanel {
    
    private static final Color DARK_BG = new Color(25, 25, 25);
    private static final Color CARD_BG = new Color(45, 45, 45);
    private static final Color ACCENT_BLUE = new Color(162, 210, 255);
    private static final Color ACCENT_PURPLE = new Color(205, 180, 219);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_SECONDARY = new Color(180, 180, 180);
    
    private String currentUser = "Student";
    private JLabel welcomeLabel;
    private JLabel quoteLabel;
    private JPanel progressPanel;
    private Timer quoteTimer;
    
    // Sample motivational quotes
    private String[] quotes = {
        "The future belongs to those who believe in the beauty of their dreams. - Eleanor Roosevelt",
        "Success is not final, failure is not fatal: it is the courage to continue that counts. - Winston Churchill",
        "The only way to do great work is to love what you do. - Steve Jobs",
        "Education is the most powerful weapon which you can use to change the world. - Nelson Mandela",
        "The expert in anything was once a beginner. - Helen Hayes",
        "Don't watch the clock; do what it does. Keep going. - Sam Levenson",
        "The capacity to learn is a gift; the ability to learn is a skill; the willingness to learn is a choice. - Brian Herbert",
        "Learning never exhausts the mind. - Leonardo da Vinci",
        "The beautiful thing about learning is that no one can take it away from you. - B.B. King",
        "Education is not preparation for life; education is life itself. - John Dewey"
    };
    
    public HomePanel() {
        initializeComponents();
        setupLayout();
        startQuoteRotation();
    }
    
    private void initializeComponents() {
        setBackground(DARK_BG);
        setLayout(new BorderLayout());
        
        // Welcome section
        JPanel welcomeSection = createWelcomeSection();
        
        // Quote section
        JPanel quoteSection = createQuoteSection();
        
        // Progress section
        progressPanel = createProgressSection();
        
        // Add components
        add(welcomeSection, BorderLayout.NORTH);
        add(quoteSection, BorderLayout.CENTER);
        add(progressPanel, BorderLayout.SOUTH);
    }
    
    private void setupLayout() {
        // Layout is already set up in initializeComponents()
        // This method is kept for consistency with other panels
    }
    
    private JPanel createWelcomeSection() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(30, 30, 20, 30));
        panel.setLayout(new BorderLayout());
        
        // Welcome message
        welcomeLabel = new JLabel("<html><h1>Welcome back, " + currentUser + "! 👋</h1></html>");
        welcomeLabel.setForeground(TEXT_PRIMARY);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 28));
        
        // Date
        JLabel dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));
        dateLabel.setForeground(TEXT_SECONDARY);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        
        panel.add(welcomeLabel, BorderLayout.WEST);
        panel.add(dateLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createQuoteSection() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        panel.setLayout(new BorderLayout());
        
        // Quote icon
        JLabel iconLabel = new JLabel("💭");
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        iconLabel.setBorder(new EmptyBorder(0, 0, 0, 15));
        
        // Quote text
        quoteLabel = new JLabel();
        quoteLabel.setForeground(TEXT_PRIMARY);
        quoteLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        quoteLabel.setVerticalAlignment(SwingConstants.TOP);
        updateQuote();
        
        JPanel quoteContent = new JPanel(new BorderLayout());
        quoteContent.setBackground(CARD_BG);
        quoteContent.add(iconLabel, BorderLayout.WEST);
        quoteContent.add(quoteLabel, BorderLayout.CENTER);
        
        panel.add(quoteContent, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createProgressSection() {
        JPanel panel = new JPanel();
        panel.setBackground(DARK_BG);
        panel.setBorder(new EmptyBorder(20, 30, 30, 30));
        panel.setLayout(new BorderLayout());
        
        // Progress title
        JLabel titleLabel = new JLabel("📊 Today's Progress");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Progress cards
        JPanel progressCards = new JPanel(new GridLayout(1, 3, 15, 0));
        progressCards.setBackground(DARK_BG);
        
        // Math progress
        JPanel mathCard = createProgressCard("Mathematics", 75, ACCENT_BLUE);
        progressCards.add(mathCard);
        
        // Physics progress
        JPanel physicsCard = createProgressCard("Physics", 60, ACCENT_PURPLE);
        progressCards.add(physicsCard);
        
        // Chemistry progress
        JPanel chemistryCard = createProgressCard("Chemistry", 85, new Color(255, 182, 193));
        progressCards.add(chemistryCard);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(progressCards, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createProgressCard(String subject, int percentage, Color accentColor) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        card.setLayout(new BorderLayout());
        
        // Subject name
        JLabel subjectLabel = new JLabel(subject);
        subjectLabel.setForeground(TEXT_PRIMARY);
        subjectLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Percentage
        JLabel percentageLabel = new JLabel(percentage + "%");
        percentageLabel.setForeground(accentColor);
        percentageLabel.setFont(new Font("Arial", Font.BOLD, 24));
        
        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(percentage);
        progressBar.setStringPainted(false);
        progressBar.setBackground(new Color(60, 60, 60));
        progressBar.setForeground(accentColor);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(0, 8));
        
        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(CARD_BG);
        topPanel.add(subjectLabel, BorderLayout.WEST);
        topPanel.add(percentageLabel, BorderLayout.EAST);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(progressBar, BorderLayout.SOUTH);
        
        return card;
    }
    
    private void updateQuote() {
        Random random = new Random();
        String quote = quotes[random.nextInt(quotes.length)];
        quoteLabel.setText("<html><div style='text-align: center; line-height: 1.4;'>" + quote + "</div></html>");
    }
    
    private void startQuoteRotation() {
        quoteTimer = new Timer(10000, new ActionListener() { // Change quote every 10 seconds
            @Override
            public void actionPerformed(ActionEvent e) {
                updateQuote();
            }
        });
        quoteTimer.start();
    }
    
    public void setUser(String username) {
        this.currentUser = username;
        welcomeLabel.setText("<html><h1>Welcome back, " + currentUser + "! 👋</h1></html>");
    }
    
    public void updateProgress(String subject, int percentage) {
        // This method can be called to update progress from other panels
        // For now, we'll just repaint the progress panel
        progressPanel.revalidate();
        progressPanel.repaint();
    }
    
    public void stopQuoteTimer() {
        if (quoteTimer != null) {
            quoteTimer.stop();
        }
    }
}

