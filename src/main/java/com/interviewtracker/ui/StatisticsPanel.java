package com.interviewtracker.ui;

import com.interviewtracker.model.Attempt;
import com.interviewtracker.model.Question;
import com.interviewtracker.model.Topic;
import com.interviewtracker.model.User;
import com.interviewtracker.services.AttemptService;
import com.interviewtracker.services.QuestionService;
import com.interviewtracker.services.TopicService;
import com.interviewtracker.services.UserService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsPanel extends JPanel {
    private UserService userService;
    private TopicService topicService;
    private QuestionService questionService;
    private AttemptService attemptService;

    private JComboBox<String> userCombo;
    private JTextArea statsArea;
    private JButton refreshButton, exportButton;
    private JLabel summaryLabel;

    public StatisticsPanel() {
        userService = new UserService();
        topicService = new TopicService();
        questionService = new QuestionService();
        attemptService = new AttemptService();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        initComponents();
        setupLayout();
        loadUsers();
        updateStatistics();
    }

    private void initComponents() {
        userCombo = new JComboBox<>();
        userCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userCombo.setPreferredSize(new Dimension(250, 35));

        refreshButton = createStyledButton("🔄 Refresh Statistics", new Color(0, 123, 255));
        exportButton = createStyledButton("💾 Export Report", new Color(40, 167, 69));

        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        statsArea.setBackground(Color.WHITE);
        statsArea.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));

        summaryLabel = new JLabel();
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summaryLabel.setForeground(new Color(52, 73, 94));
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void setupLayout() {
        // Top Panel
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Summary Panel
        JPanel summaryPanel = createSummaryPanel();
        add(summaryPanel, BorderLayout.CENTER);

        // Stats Area
        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        scrollPane.setPreferredSize(new Dimension(1200, 500));
        add(scrollPane, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        panel.add(new JLabel("📊 Select User:"));
        panel.add(userCombo);
        panel.add(refreshButton);
        panel.add(exportButton);

        userCombo.addActionListener(e -> updateStatistics());
        refreshButton.addActionListener(e -> {
            loadUsers();
            updateStatistics();
        });
        exportButton.addActionListener(e -> exportReport());

        return panel;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 15));
        panel.setBackground(new Color(240, 242, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create summary cards
        panel.add(createSummaryCard("📊 Total Users", String.valueOf(userService.getAllUsers().size()), new Color(52, 73, 94)));
        panel.add(createSummaryCard("📚 Total Topics", String.valueOf(topicService.getAllTopics().size()), new Color(46, 134, 222)));
        panel.add(createSummaryCard("❓ Total Questions", String.valueOf(questionService.getAllQuestions().size()), new Color(46, 204, 113)));
        panel.add(createSummaryCard("📝 Total Attempts", String.valueOf(getTotalAttempts()), new Color(155, 89, 182)));

        return panel;
    }

    private JPanel createSummaryCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(108, 117, 125));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private int getTotalAttempts() {
        int total = 0;
        List<User> users = userService.getAllUsers();
        for (User user : users) {
            total += attemptService.getUserAttempts(user.getUserId()).size();
        }
        return total;
    }

    private void loadUsers() {
        userCombo.removeAllItems();
        userCombo.addItem("📊 Overall Statistics");

        List<User> users = userService.getAllUsers();
        for (User user : users) {
            userCombo.addItem("👤 " + user.getUserId() + " - " + user.getName());
        }
    }

    private void updateStatistics() {
        String selectedUser = (String) userCombo.getSelectedItem();

        if (selectedUser == null || selectedUser.equals("📊 Overall Statistics")) {
            statsArea.setText(getOverallStatistics());
        } else {
            int userId = Integer.parseInt(selectedUser.split(" - ")[0].replace("👤 ", ""));
            statsArea.setText(getUserStatistics(userId));
        }
    }

    private String getOverallStatistics() {
        StringBuilder sb = new StringBuilder();

        sb.append("╔════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append("║                         📊 OVERALL SYSTEM STATISTICS                       ║\n");
        sb.append("╚════════════════════════════════════════════════════════════════════════════╝\n\n");

        List<User> users = userService.getAllUsers();
        List<Topic> topics = topicService.getAllTopics();
        List<Question> questions = questionService.getAllQuestions();

        sb.append("📈 SUMMARY METRICS\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("%-25s: %d\n", "Total Users", users.size()));
        sb.append(String.format("%-25s: %d\n", "Total Topics", topics.size()));
        sb.append(String.format("%-25s: %d\n\n", "Total Questions", questions.size()));

        // Attempt statistics
        int totalAttempts = 0;
        int totalPassed = 0;
        int totalFailed = 0;
        int totalPending = 0;

        Map<String, Integer> topicAttempts = new HashMap<>();
        Map<String, Integer> topicPassedCount = new HashMap<>();
        Map<String, Integer> difficultyStats = new HashMap<>();

        for (User user : users) {
            List<Attempt> attempts = attemptService.getUserAttempts(user.getUserId());
            totalAttempts += attempts.size();

            for (Attempt attempt : attempts) {
                if (attempt.getStatus().equals("Pass")) totalPassed++;
                else if (attempt.getStatus().equals("Fail")) totalFailed++;
                else totalPending++;

                Question question = questionService.getQuestionById(attempt.getQuestionId());
                if (question != null) {
                    Topic topic = topicService.getTopicById(question.getTopicId());
                    String topicName = (topic != null) ? topic.getTopicName() : "Unknown";
                    topicAttempts.put(topicName, topicAttempts.getOrDefault(topicName, 0) + 1);
                    if (attempt.getStatus().equals("Pass")) {
                        topicPassedCount.put(topicName, topicPassedCount.getOrDefault(topicName, 0) + 1);
                    }

                    String difficulty = question.getDifficulty();
                    difficultyStats.put(difficulty, difficultyStats.getOrDefault(difficulty, 0) + 1);
                }
            }
        }

        sb.append("📝 ATTEMPT STATISTICS\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("%-25s: %d\n", "Total Attempts", totalAttempts));
        sb.append(String.format("%-25s: %d (%.1f%%)\n", "✅ Passed", totalPassed,
                totalAttempts > 0 ? (totalPassed * 100.0 / totalAttempts) : 0));
        sb.append(String.format("%-25s: %d (%.1f%%)\n", "❌ Failed", totalFailed,
                totalAttempts > 0 ? (totalFailed * 100.0 / totalAttempts) : 0));
        sb.append(String.format("%-25s: %d (%.1f%%)\n\n", "⏳ Pending", totalPending,
                totalAttempts > 0 ? (totalPending * 100.0 / totalAttempts) : 0));

        if (totalAttempts > 0) {
            double successRate = (totalPassed * 100.0) / totalAttempts;
            String grade = successRate >= 80 ? "🌟 Excellent" :
                    successRate >= 60 ? "👍 Good" :
                            successRate >= 40 ? "📖 Needs Practice" : "⚠️ Needs Improvement";
            sb.append(String.format("🎯 Overall Success Rate: %.1f%% (%s)\n\n", successRate, grade));
        }

        sb.append("📚 TOPIC PERFORMANCE\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        for (Map.Entry<String, Integer> entry : topicAttempts.entrySet()) {
            String topicName = entry.getKey();
            int total = entry.getValue();
            int passed = topicPassedCount.getOrDefault(topicName, 0);
            double rate = (passed * 100.0) / total;

            String bar = createProgressBar(rate);
            sb.append(String.format("%-25s: %3d attempts | %3d passed | %5.1f%% %s\n",
                    topicName, total, passed, rate, bar));
        }

        return sb.toString();
    }

    private String getUserStatistics(int userId) {
        StringBuilder sb = new StringBuilder();
        User user = userService.getUserById(userId);

        if (user == null) {
            return "User not found!";
        }

        sb.append("╔════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║                    📊 USER STATISTICS: %-30s║\n", user.getName()));
        sb.append("╚════════════════════════════════════════════════════════════════════════════╝\n\n");

        sb.append("👤 USER PROFILE\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("%-25s: %s\n", "Name", user.getName()));
        sb.append(String.format("%-25s: %s\n\n", "Email", user.getEmail()));

        List<Attempt> attempts = attemptService.getUserAttempts(userId);
        double successRate = attemptService.getUserSuccessRate(userId);

        int passed = 0, failed = 0, pending = 0;
        for (Attempt attempt : attempts) {
            if (attempt.getStatus().equals("Pass")) passed++;
            else if (attempt.getStatus().equals("Fail")) failed++;
            else pending++;
        }

        sb.append("📈 PERFORMANCE SUMMARY\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("%-25s: %d\n", "Total Attempts", attempts.size()));
        sb.append(String.format("%-25s: %d\n", "✅ Passed", passed));
        sb.append(String.format("%-25s: %d\n", "❌ Failed", failed));
        sb.append(String.format("%-25s: %d\n", "⏳ Pending", pending));
        sb.append(String.format("%-25s: %.1f%%\n\n", "🎯 Success Rate", successRate));

        // Difficulty breakdown
        Map<String, Integer> difficultyAttempts = new HashMap<>();
        Map<String, Integer> difficultyPassed = new HashMap<>();

        for (Attempt attempt : attempts) {
            Question question = questionService.getQuestionById(attempt.getQuestionId());
            if (question != null) {
                String difficulty = question.getDifficulty();
                difficultyAttempts.put(difficulty, difficultyAttempts.getOrDefault(difficulty, 0) + 1);
                if (attempt.getStatus().equals("Pass")) {
                    difficultyPassed.put(difficulty, difficultyPassed.getOrDefault(difficulty, 0) + 1);
                }
            }
        }

        sb.append("⭐ DIFFICULTY BREAKDOWN\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        String[] difficulties = {"Easy", "Medium", "Hard"};
        for (String diff : difficulties) {
            int total = difficultyAttempts.getOrDefault(diff, 0);
            int pass = difficultyPassed.getOrDefault(diff, 0);
            if (total > 0) {
                double rate = (pass * 100.0) / total;
                String bar = createProgressBar(rate);
                sb.append(String.format("%-8s: %3d attempts | %5.1f%% %s\n", diff, total, rate, bar));
            } else {
                sb.append(String.format("%-8s: No attempts yet\n", diff));
            }
        }

        sb.append("\n📝 RECENT ATTEMPTS (Last 5)\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        for (int i = 0; i < Math.min(5, attempts.size()); i++) {
            Attempt attempt = attempts.get(i);
            Question question = questionService.getQuestionById(attempt.getQuestionId());
            String questionTitle = (question != null) ? question.getTitle() : "Unknown";
            String statusIcon = attempt.getStatus().equals("Pass") ? "✅" :
                    attempt.getStatus().equals("Fail") ? "❌" : "⏳";

            sb.append(String.format("%d. %s %s\n", i + 1, statusIcon, questionTitle));
            sb.append(String.format("   ⏱️ Time: %d seconds | 📅 %s\n\n",
                    attempt.getTimeTaken(), attempt.getAttemptDate()));
        }

        return sb.toString();
    }

    private String createProgressBar(double percentage) {
        int barLength = 20;
        int filledLength = (int) Math.round(percentage / 100 * barLength);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        bar.append("]");
        return bar.toString();
    }

    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report");
        fileChooser.setSelectedFile(new java.io.File("interview_report.txt"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.FileWriter writer = new java.io.FileWriter(fileChooser.getSelectedFile());
                writer.write(statsArea.getText());
                writer.close();
                showSuccessDialog("✅ Report exported successfully!");
            } catch (Exception e) {
                showErrorDialog("❌ Failed to export report!");
            }
        }
    }

    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}