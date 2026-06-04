package com.interviewtracker.ui;

import com.interviewtracker.model.Attempt;
import com.interviewtracker.model.Question;
import com.interviewtracker.model.User;
import com.interviewtracker.services.AttemptService;
import com.interviewtracker.services.QuestionService;
import com.interviewtracker.services.UserService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminAttemptPanel extends JPanel {
    private JTable attemptTable;
    private DefaultTableModel tableModel;
    private AttemptService attemptService;
    private UserService userService;
    private QuestionService questionService;
    private JComboBox<String> userFilter;
    private JButton refreshButton;

    public AdminAttemptPanel() {
        attemptService = new AttemptService();
        userService = new UserService();
        questionService = new QuestionService();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        setupPanel();
        refreshTable();
    }

    private void setupPanel() {
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        filterPanel.add(new JLabel("Filter by User:"));
        userFilter = new JComboBox<>();
        userFilter.addItem("All Users");
        List<User> users = userService.getAllUsers();
        for (User user : users) {
            userFilter.addItem(user.getUserId() + " - " + user.getName());
        }
        userFilter.setPreferredSize(new Dimension(200, 30));
        filterPanel.add(userFilter);

        refreshButton = new JButton("🔄 Refresh");
        refreshButton.setBackground(new Color(0, 123, 255));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> refreshTable());
        filterPanel.add(refreshButton);

        add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "User", "Question", "Status", "Time (s)", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attemptTable = new JTable(tableModel);
        attemptTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(attemptTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        userFilter.addActionListener(e -> refreshTable());
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        String selectedUser = (String) userFilter.getSelectedItem();

        if (selectedUser == null || selectedUser.equals("All Users")) {
            // Show all attempts
            List<User> users = userService.getAllUsers();
            for (User user : users) {
                List<Attempt> attempts = attemptService.getUserAttempts(user.getUserId());
                addAttemptsToTable(attempts);
            }
        } else {
            int userId = Integer.parseInt(selectedUser.split(" - ")[0]);
            List<Attempt> attempts = attemptService.getUserAttempts(userId);
            addAttemptsToTable(attempts);
        }
    }

    private void addAttemptsToTable(List<Attempt> attempts) {
        for (Attempt attempt : attempts) {
            User user = userService.getUserById(attempt.getUserId());
            Question question = questionService.getQuestionById(attempt.getQuestionId());

            tableModel.addRow(new Object[]{
                    attempt.getAttemptId(),
                    user != null ? user.getName() : "Unknown",
                    question != null ? question.getTitle() : "Unknown",
                    attempt.getStatus(),
                    attempt.getTimeTaken(),
                    attempt.getAttemptDate()
            });
        }
    }
}