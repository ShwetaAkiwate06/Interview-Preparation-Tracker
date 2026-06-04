package com.interviewtracker.services;

import com.interviewtracker.dao.UserDAO;
import com.interviewtracker.model.User;

import javax.swing.*;
import java.util.List;

public class UserService {
    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    // Update your registerUser method in UserService.java:
    public boolean registerUser(String name, String email, String password) {
        // Validate input
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "❌ Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (email == null || !email.contains("@")) {
            JOptionPane.showMessageDialog(null, "❌ Invalid email format!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (password == null || password.length() < 4) {
            JOptionPane.showMessageDialog(null, "❌ Password must be at least 4 characters!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Check if user already exists - with detailed logging
        User existingUser = userDAO.getUserByEmail(email);
        if (existingUser != null) {
            System.out.println("Registration failed - Email already exists: " + email);
            JOptionPane.showMessageDialog(null, "❌ Email already exists! Please use a different email.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Proceed with registration
        User user = new User(name, email, password);
        boolean result = userDAO.registerUser(user);

        if (result) {
            System.out.println("User registered successfully: " + email);
            JOptionPane.showMessageDialog(null, "✅ Account created successfully! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            System.out.println("Registration failed for: " + email);
            JOptionPane.showMessageDialog(null, "❌ Registration failed! Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        return result;
    }
    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public boolean updateUser(int userId, String name, String email) {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            System.out.println("❌ User not found!");
            return false;
        }

        user.setName(name);
        user.setEmail(email);
        return userDAO.updateUser(user);
    }

    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }

    public void displayAllUsers() {
        List<User> users = getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            System.out.println("\n📋 List of Users:");
            for (User user : users) {
                System.out.println(user);
            }
        }
    }
    // Add to UserService class

    public User authenticate(String email, String password) {
        return userDAO.authenticate(email, password);
    }



    public boolean changePassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 4) {
            JOptionPane.showMessageDialog(null, "Password must be at least 4 characters!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return userDAO.changePassword(userId, newPassword);
    }
}