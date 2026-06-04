package com.interviewtracker.ui;

import com.interviewtracker.model.User;
import com.interviewtracker.services.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private User currentUser;
    private UserService userService;
    private TopicService topicService;
    private QuestionService questionService;
    private AttemptService attemptService;

    public DashboardPanel(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        this.topicService = new TopicService();
        this.questionService = new QuestionService();
        this.attemptService = new AttemptService();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        setupDashboard();
    }

    private void setupDashboard() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(248, 249, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // Welcome panel
        JPanel welcomePanel = createWelcomePanel();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 0.2;
        mainPanel.add(welcomePanel, gbc);

        // Stats cards
        JPanel statsPanel = createStatsGrid();
        gbc.gridy = 1;
        gbc.weighty = 0.3;
        mainPanel.add(statsPanel, gbc);

        // Motivational quote
        JPanel quotePanel = createQuotePanel();
        gbc.gridy = 2;
        gbc.weighty = 0.1;
        mainPanel.add(quotePanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel welcomeLabel = new JLabel("🎯 Welcome back, " + currentUser.getName() + "!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(Color.WHITE);

        JLabel tipLabel = new JLabel("Keep practicing! Every attempt brings you closer to your dream job.");
        tipLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tipLabel.setForeground(new Color(200, 200, 200));

        panel.add(welcomeLabel, BorderLayout.NORTH);
        panel.add(tipLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatsGrid() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 15));
        panel.setBackground(new Color(248, 249, 250));

        int totalAttempts = attemptService.getUserAttempts(currentUser.getUserId()).size();
        double successRate = attemptService.getUserSuccessRate(currentUser.getUserId());

        panel.add(createDashboardCard("📊 Total Attempts", String.valueOf(totalAttempts), "Practice attempts", new Color(52, 73, 94)));
        panel.add(createDashboardCard("🎯 Success Rate", String.format("%.1f%%", successRate), "Your accuracy", new Color(46, 134, 222)));
        panel.add(createDashboardCard("📚 Topics Covered", String.valueOf(topicService.getAllTopics().size()), "Available topics", new Color(46, 204, 113)));
        panel.add(createDashboardCard("❓ Questions", String.valueOf(questionService.getAllQuestions().size()), "Practice questions", new Color(155, 89, 182)));

        return panel;
    }

    private JPanel createDashboardCard(String title, String value, String subtitle, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(new Color(108, 117, 125));
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createQuotePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 243, 205));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 193, 7)),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        String[] quotes = {
                "💡 \"The secret of getting ahead is getting started.\" - Mark Twain",
                "💡 \"Practice isn't the thing you do once you're good. It's the thing you do that makes you good.\" - Malcolm Gladwell",
                "💡 \"Success is the sum of small efforts, repeated day in and day out.\" - Robert Collier",
                "💡 \"The only way to do great work is to love what you do.\" - Steve Jobs"
        };

        String randomQuote = quotes[(int)(Math.random() * quotes.length)];
        JLabel quoteLabel = new JLabel(randomQuote);
        quoteLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        quoteLabel.setForeground(new Color(133, 100, 4));

        panel.add(quoteLabel, BorderLayout.CENTER);

        return panel;
    }
}