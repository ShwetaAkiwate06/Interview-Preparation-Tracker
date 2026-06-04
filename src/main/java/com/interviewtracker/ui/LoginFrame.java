package com.interviewtracker.ui;

import com.interviewtracker.model.User;
import com.interviewtracker.services.UserService;
import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private UserService userService;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private User loggedInUser;

    public LoginFrame() {
        initLookAndFeel();
        userService = new UserService();
        setupFrame();
    }

    private void initLookAndFeel() {
        try {
            FlatIntelliJLaf.setup();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupFrame() {
        setTitle("🔐 Interview Preparation Tracker - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 249, 250));

        // Header
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // Login form
        mainPanel.add(createLoginForm(), BorderLayout.CENTER);

        // Footer
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(450, 120));

        JLabel titleLabel = new JLabel("🎯 Interview Tracker", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Track Your Interview Preparation", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(200, 200, 200));

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(subtitleLabel, BorderLayout.SOUTH);
        textPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        header.add(textPanel, BorderLayout.CENTER);

        return header;
    }

    private JPanel createLoginForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Email
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel emailLabel = new JLabel("📧 Email Address");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(emailLabel, gbc);

        gbc.gridy = 1;
        emailField = new JTextField(20);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailField.setPreferredSize(new Dimension(300, 35));
        panel.add(emailField, gbc);

        // Password
        gbc.gridy = 2;
        JLabel passwordLabel = new JLabel("🔒 Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(passwordLabel, gbc);

        gbc.gridy = 3;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setPreferredSize(new Dimension(300, 35));
        panel.add(passwordField, gbc);

        // Login Button
        gbc.gridy = 4;
        loginButton = createStyledButton("🔐 Login", new Color(0, 123, 255));
        loginButton.setPreferredSize(new Dimension(300, 40));
        panel.add(loginButton, gbc);

        // Register Button
        gbc.gridy = 5;
        registerButton = createStyledButton("📝 Create New Account", new Color(40, 167, 69));
        registerButton.setPreferredSize(new Dimension(300, 40));
        panel.add(registerButton, gbc);

        // Actions
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> showRegisterDialog());

        // Enter key to login
        getRootPane().setDefaultButton(loginButton);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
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

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(new Color(240, 242, 245));
        footer.setPreferredSize(new Dimension(450, 40));

        JLabel footerLabel = new JLabel("© 2024 Interview Preparation Tracker");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(108, 117, 125));
        footer.add(footerLabel);

        return footer;
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = userService.authenticate(email, password);

        if (user != null) {
            loggedInUser = user;
            JOptionPane.showMessageDialog(this, "Welcome back, " + user.getName() + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
            openMainFrame();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid email or password!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRegisterDialog() {
        JDialog registerDialog = new JDialog(this, "Register New Account", true);
        registerDialog.setSize(400, 500);
        registerDialog.setLocationRelativeTo(this);
        registerDialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridy = 1;
        JTextField nameField = new JTextField(20);
        nameField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(nameField, gbc);

        // Email
        gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridy = 3;
        JTextField regEmailField = new JTextField(20);
        regEmailField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(regEmailField, gbc);

        // Password
        gbc.gridy = 4;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridy = 5;
        JPasswordField regPasswordField = new JPasswordField(20);
        regPasswordField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(regPasswordField, gbc);

        // Confirm Password
        gbc.gridy = 6;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridy = 7;
        JPasswordField confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setPreferredSize(new Dimension(250, 35));
        formPanel.add(confirmPasswordField, gbc);

        // Register Button
        gbc.gridy = 8;
        JButton regButton = new JButton("Create Account");
        regButton.setBackground(new Color(40, 167, 69));
        regButton.setForeground(Color.WHITE);
        regButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        formPanel.add(regButton, gbc);

        regButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = regEmailField.getText().trim();
            String password = new String(regPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(registerDialog, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(registerDialog, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (userService.registerUser(name, email, password)) {
                registerDialog.dispose();
            }
        });

        registerDialog.add(formPanel, BorderLayout.CENTER);
        registerDialog.setVisible(true);
    }

    private void openMainFrame() {
        MainFrame mainFrame = new MainFrame(loggedInUser);
        mainFrame.setVisible(true);
        this.dispose();
    }
}
