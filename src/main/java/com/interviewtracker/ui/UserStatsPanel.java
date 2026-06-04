package com.interviewtracker.ui;

import com.interviewtracker.model.Attempt;
import com.interviewtracker.model.Question;
import com.interviewtracker.model.User;
import com.interviewtracker.services.AttemptService;
import com.interviewtracker.services.QuestionService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class UserStatsPanel extends JPanel {
    private User currentUser;
    private AttemptService attemptService;
    private QuestionService questionService;
    private JTextArea statsArea;
    private JLabel overallRateLabel;
    private JProgressBar progressBar;

    public UserStatsPanel(User user) {
        this.currentUser = user;
        this.attemptService = new AttemptService();
        this.questionService = new QuestionService();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        setupStats();
        refreshStats();
    }

    private void setupStats() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel titleLabel = new JLabel("📊 My Progress Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Progress circle (simulated)
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        progressBar.setForeground(new Color(40, 167, 69));
        progressBar.setPreferredSize(new Dimension(200, 30));
        progressPanel.add(progressBar, BorderLayout.CENTER);

        headerPanel.add(progressPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Stats area
        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        statsArea.setBackground(Color.WHITE);
        statsArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setPreferredSize(new Dimension(1000, 500));
        add(scrollPane, BorderLayout.CENTER);

        // Refresh button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton refreshButton = new JButton("🔄 Refresh Statistics");
        refreshButton.setBackground(new Color(0, 123, 255));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.addActionListener(e -> refreshStats());
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void refreshStats() {
        StringBuilder sb = new StringBuilder();

        List<Attempt> attempts = attemptService.getUserAttempts(currentUser.getUserId());
        double successRate = attemptService.getUserSuccessRate(currentUser.getUserId());

        // Update progress bar
        progressBar.setValue((int) successRate);
        progressBar.setString(String.format("Success Rate: %.1f%%", successRate));

        int passed = 0, failed = 0, pending = 0;
        for (Attempt attempt : attempts) {
            if (attempt.getStatus().equals("Pass")) passed++;
            else if (attempt.getStatus().equals("Fail")) failed++;
            else pending++;
        }

        sb.append("╔════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append("║                           📊 PERSONAL STATISTICS                            ║\n");
        sb.append("╚════════════════════════════════════════════════════════════════════════════╝\n\n");

        sb.append("👤 USER: ").append(currentUser.getName()).append("\n");
        sb.append("📧 EMAIL: ").append(currentUser.getEmail()).append("\n\n");

        sb.append("📈 PERFORMANCE SUMMARY\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("%-25s: %d\n", "Total Attempts", attempts.size()));
        sb.append(String.format("%-25s: %d (%.1f%%)\n", "✅ Passed", passed,
                attempts.size() > 0 ? (passed * 100.0 / attempts.size()) : 0));
        sb.append(String.format("%-25s: %d (%.1f%%)\n", "❌ Failed", failed,
                attempts.size() > 0 ? (failed * 100.0 / attempts.size()) : 0));
        sb.append(String.format("%-25s: %d\n\n", "⏳ Pending", pending));

        // Difficulty breakdown
        int easyAttempts = 0, mediumAttempts = 0, hardAttempts = 0;
        int easyPassed = 0, mediumPassed = 0, hardPassed = 0;

        for (Attempt attempt : attempts) {
            Question question = questionService.getQuestionById(attempt.getQuestionId());
            if (question != null) {
                switch (question.getDifficulty()) {
                    case "Easy":
                        easyAttempts++;
                        if (attempt.getStatus().equals("Pass")) easyPassed++;
                        break;
                    case "Medium":
                        mediumAttempts++;
                        if (attempt.getStatus().equals("Pass")) mediumPassed++;
                        break;
                    case "Hard":
                        hardAttempts++;
                        if (attempt.getStatus().equals("Pass")) hardPassed++;
                        break;
                }
            }
        }

        sb.append("⭐ DIFFICULTY BREAKDOWN\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("%-10s: %3d attempts | %3d passed | %5.1f%%\n",
                "Easy", easyAttempts, easyPassed, easyAttempts > 0 ? (easyPassed * 100.0 / easyAttempts) : 0));
        sb.append(String.format("%-10s: %3d attempts | %3d passed | %5.1f%%\n",
                "Medium", mediumAttempts, mediumPassed, mediumAttempts > 0 ? (mediumPassed * 100.0 / mediumAttempts) : 0));
        sb.append(String.format("%-10s: %3d attempts | %3d passed | %5.1f%%\n\n",
                "Hard", hardAttempts, hardPassed, hardAttempts > 0 ? (hardPassed * 100.0 / hardAttempts) : 0));

        // Recent attempts
        sb.append("📝 RECENT ATTEMPTS\n");
        sb.append("─────────────────────────────────────────────────────────────────────────────\n");
        for (int i = 0; i < Math.min(10, attempts.size()); i++) {
            Attempt attempt = attempts.get(i);
            Question question = questionService.getQuestionById(attempt.getQuestionId());
            String questionTitle = (question != null) ? question.getTitle() : "Unknown";
            String statusIcon = attempt.getStatus().equals("Pass") ? "✅" :
                    attempt.getStatus().equals("Fail") ? "❌" : "⏳";

            sb.append(String.format("%d. %s %s\n", i + 1, statusIcon, questionTitle));
            sb.append(String.format("   ⏱️ Time: %d seconds | 📅 %s\n\n",
                    attempt.getTimeTaken(), attempt.getAttemptDate()));
        }

        statsArea.setText(sb.toString());
    }
}