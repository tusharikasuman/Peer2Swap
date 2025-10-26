# Study Progress Tracker 📚

A comprehensive Java Swing desktop application inspired by Notion's design, built for students to track their learning progress, manage tasks, and maintain study journals.

## ✨ Features

### 🏠 Home Dashboard
- Welcome message with user name
- Daily motivational quotes (rotating every 10 seconds)
- Progress summary with visual progress bars
- Study streak tracking

### 📒 Notes Management
- Rich text editor with formatting options (Bold, Italic, Underline)
- Save, edit, and delete notes
- Local file storage with auto-save
- Note list with timestamps

### ✅ Task List
- Add/remove tasks with priority levels (High, Medium, Low)
- Checkbox completion tracking
- Progress statistics
- Clear completed tasks option

### 📊 Study Progress
- Custom-drawn charts (Line, Bar, Pie)
- Progress tracking over time
- Subject-wise completion percentages
- Time spent visualization
- Manual progress updates

### 📔 Study Journal
- Daily diary entries with auto-dating
- Date navigation (previous/next/today)
- Word count tracking
- Auto-save every 30 seconds
- Historical entry viewing

### 💬 Chat Room
- Local chat functionality
- Username customization
- Message timestamps
- Chat history persistence
- Online users simulation

### ⚙️ Settings
- Dark/Light theme toggle
- Color scheme customization
- Font size adjustment
- User preferences
- Data export/import
- Reset functionality

## 🎨 Design Features

- **Dark Theme**: Elegant dark color scheme inspired by Notion
- **Sidebar Navigation**: Fixed left sidebar with hover effects
- **Card Layout**: Rounded corners and modern card design
- **Color Palette**: Pastel accents (#A2D2FF, #CDB4DB)
- **Smooth Animations**: Fade effects and transitions
- **Responsive Design**: Adapts to different window sizes

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- No additional dependencies required

### Running the Application

#### Windows
```bash
run_study_tracker.bat
```

#### Manual Compilation
```bash
javac -cp . *.java
java StudyProgressTracker
```

## 📁 Project Structure

```
StudyProgressTracker/
├── StudyProgressTracker.java    # Main application class
├── HomePanel.java              # Dashboard with quotes and progress
├── NotesPanel.java             # Rich text editor for notes
├── TaskListPanel.java          # Task management with priorities
├── StudyProgressPanel.java     # Charts and progress tracking
├── JournalPanel.java           # Daily diary entries
├── ChatRoomPanel.java          # Local chat functionality
├── SettingsPanel.java          # User preferences and settings
├── run_study_tracker.bat       # Windows run script
└── README.md                   # This file
```

## 💾 Data Storage

The application uses local file storage:
- `notes.dat` - Notes data
- `tasks.dat` - Task list data
- `journal.dat` - Journal entries
- `chat.dat` - Chat history
- `progress.dat` - Study progress data

## 🎯 Key Features

### Modular Design
- Each panel is a separate class
- Easy to extend and modify
- Clean separation of concerns

### Data Persistence
- Automatic saving of user data
- File-based storage (no database required)
- Import/export functionality

### User Experience
- Intuitive sidebar navigation
- Consistent dark theme
- Responsive design
- Keyboard shortcuts

## 🔧 Customization

### Themes
- Dark theme (default)
- Light theme option
- Custom color schemes
- Font size adjustment

### User Preferences
- Username customization
- Auto-save settings
- Notification preferences
- Data management options

## 📊 Study Tracking

### Progress Monitoring
- Visual progress bars
- Subject-wise tracking
- Time spent analysis
- Achievement streaks

### Data Visualization
- Line charts for progress over time
- Bar charts for subject completion
- Pie charts for time distribution
- Custom-drawn graphics

## 🎨 Visual Design

### Color Scheme
- Primary: Dark backgrounds (#191919, #2D2D2D)
- Accent: Blue (#A2D2FF), Purple (#CDB4DB)
- Text: White (#FFFFFF), Secondary (#B4B4B4)
- Cards: Medium dark (#2D2D2D)

### Typography
- Primary: Arial, 14px
- Headers: Arial Bold, 16-24px
- Secondary: Arial, 12px

## 🚀 Future Enhancements

- [ ] Pomodoro timer integration
- [ ] Study streak notifications
- [ ] AI-based study recommendations
- [ ] Cloud synchronization
- [ ] Mobile companion app
- [ ] Advanced analytics
- [ ] Study group features

## 📝 License

This project is open source and available under the MIT License.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit issues and enhancement requests.

## 📞 Support

For support or questions, please open an issue in the project repository.

---

**Study Progress Tracker** - Your personal study companion! 📚✨