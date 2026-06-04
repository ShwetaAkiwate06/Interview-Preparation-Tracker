package com.interviewtracker.ui;

import com.interviewtracker.model.User;
import com.interviewtracker.services.UserService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UserProfilePanel extends JPanel {
    private User currentUser;
    private UserService userService;
    private JTextField nameField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private JLabel userIdLabel, roleLabel, joinedDateLabel;

    public UserProfilePanel(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        setupProfile();
    }

    private void setupProfile() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("👤 My Profile");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // User ID
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("User ID:"), gbc);
        gbc.gridx = 1;
        userIdLabel = new JLabel(String.valueOf(currentUser.getUserId()));
        userIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        mainPanel.add(userIdLabel, gbc);

        // Name
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(currentUser.getName(), 20);
        nameField.setPreferredSize(new Dimension(250, 35));
        mainPanel.add(nameField, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(currentUser.getEmail(), 20);
        emailField.setPreferredSize(new Dimension(250, 35));
        mainPanel.add(emailField, gbc);

        // Role
        gbc.gridx = 0;
        gbc.gridy = 4;
        mainPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        roleLabel = new JLabel(currentUser.getRole());
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        roleLabel.setForeground(currentUser.isAdmin() ? new Color(220, 53, 69) : new Color(40, 167, 69));
        mainPanel.add(roleLabel, gbc);

        // Separator
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        mainPanel.add(new JSeparator(), gbc);

        // Change Password Section
        JLabel passwordTitle = new JLabel("Change Password");
        passwordTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc.gridy = 6;
        mainPanel.add(passwordTitle, gbc);

        gbc.gridy = 7;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(250, 35));
        mainPanel.add(passwordField, gbc);

        gbc.gridy = 8;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setPreferredSize(new Dimension(250, 35));
        mainPanel.add(confirmPasswordField, gbc);

        // Buttons
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);

        JButton updateButton = createButton("💾 Update Profile", new Color(0, 123, 255));
        JButton changePasswordButton = createButton("🔒 Change Password", new Color(40, 167, 69));

        updateButton.addActionListener(e -> updateProfile());
        changePasswordButton.addActionListener(e -> changePassword());

        buttonPanel.add(updateButton);
        buttonPanel.add(changePasswordButton);
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text, Color bgColor) {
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

    private void updateProfile() {
        String newName = nameField.getText().trim();
        String newEmail = emailField.getText().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userService.updateUser(currentUser.getUserId(), newName, newEmail)) {
            currentUser.setName(newName);
            currentUser.setEmail(newEmail);
            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changePassword() {
        String newPassword = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a password!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userService.changePassword(currentUser.getUserId(), newPassword)) {
            JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            passwordField.setText("");
            confirmPasswordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to change password!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}