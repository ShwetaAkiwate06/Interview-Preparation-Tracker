package com.interviewtracker.ui;

import com.interviewtracker.model.User;
import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private User currentUser;

    public MainFrame(User user) {
        this.currentUser = user;
        initModernLookAndFeel();
        setupFrame();
    }

    private void initModernLookAndFeel() {
        try {
            FlatIntelliJLaf.setup();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupFrame() {
        setTitle("🎯 Interview Preparation Tracker - " + currentUser.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 850);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 249, 250));

        // Header with user info
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // Tabbed Pane - conditional tabs based on role
        JTabbedPane tabbedPane = createStyledTabbedPane();
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Footer
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(1400, 80));

        // Title section
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("🎯 Interview Preparation Tracker");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        titlePanel.add(titleLabel, BorderLayout.NORTH);

        // User info section
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        userPanel.setOpaque(false);

        JLabel userLabel = new JLabel("👤 " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("🚪 Logout");
        logoutButton.setBackground(new Color(220, 53, 69));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logoutButton.addActionListener(e -> logout());

        userPanel.add(userLabel);
        userPanel.add(logoutButton);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);

        return header;
    }

    private JTabbedPane createStyledTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Always show dashboard
        tabbedPane.addTab("🎨 Dashboard", new DashboardPanel(currentUser));

        // For non-admin users - only show their own data
        if (!currentUser.isAdmin()) {
            tabbedPane.addTab("📝 My Profile", new UserProfilePanel(currentUser));
            tabbedPane.addTab("❓ Practice Questions", new PracticePanel(currentUser));
            tabbedPane.addTab("📊 My Progress", new UserStatsPanel(currentUser));
        }
        // For admin users - show all management panels
        else {
            tabbedPane.addTab("👤 Users", new AdminUserPanel());
            tabbedPane.addTab("📚 Topics", new TopicPanel());
            tabbedPane.addTab("❓ Questions", new QuestionPanel());
            tabbedPane.addTab("📝 Attempts", new AdminAttemptPanel());
            tabbedPane.addTab("📊 Statistics", new StatisticsPanel());
        }

        return tabbedPane;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(new Color(240, 242, 245));
        footer.setPreferredSize(new Dimension(1400, 35));

        JLabel footerLabel = new JLabel("© 2024 Interview Preparation Tracker | Built with Java & JDBC");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(108, 117, 125));
        footer.add(footerLabel);

        return footer;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}