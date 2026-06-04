package com.interviewtracker.ui;

import com.interviewtracker.model.Topic;
import com.interviewtracker.services.TopicService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class TopicPanel extends JPanel {
    private JTable topicTable;
    private DefaultTableModel tableModel;
    private TopicService topicService;
    private JTextField nameField, searchField;
    private JButton addButton, updateButton, deleteButton, refreshButton, clearButton;
    private int selectedTopicId = -1;
    private JLabel statsLabel;

    public TopicPanel() {
        topicService = new TopicService();
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        initComponents();
        setupLayout();
        refreshTopicTable();
        updateStats();
    }

    private void initComponents() {
        nameField = createStyledTextField();
        searchField = createStyledTextField();

        addButton = createStyledButton("➕ Add Topic", new Color(40, 167, 69));
        updateButton = createStyledButton("✏️ Update Topic", new Color(0, 123, 255));
        deleteButton = createStyledButton("🗑️ Delete Topic", new Color(220, 53, 69));
        refreshButton = createStyledButton("🔄 Refresh", new Color(108, 117, 125));
        clearButton = createStyledButton("🗑️ Clear Form", new Color(108, 117, 125));

        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(300, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(206, 212, 218)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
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
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.NORTH);

        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        JPanel statsPanel = createStatsPanel();
        add(statsPanel, BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("📚 Topic Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        panel.add(titleLabel, gbc);

        // Separator
        JSeparator separator = new JSeparator();
        gbc.gridy = 1;
        panel.add(separator, gbc);

        // Topic Name
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel nameLabel = new JLabel("🏷️ Topic Name");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(nameLabel, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        panel.add(nameField, gbc);

        // Search
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel searchLabel = new JLabel("🔍 Search Topic");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(searchLabel, gbc);

        gbc.gridx = 1;
        panel.add(searchField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(clearButton);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        panel.add(buttonPanel, gbc);

        // Event Listeners
        addButton.addActionListener(e -> addTopic());
        updateButton.addActionListener(e -> updateTopic());
        deleteButton.addActionListener(e -> deleteTopic());
        refreshButton.addActionListener(e -> refreshTopicTable());
        clearButton.addActionListener(e -> clearForm());
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchTopics();
            }
        });

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"ID", "Topic Name", "Questions Count"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        topicTable = new JTable(tableModel);
        styleTable(topicTable);

        JScrollPane scrollPane = new JScrollPane(topicTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(0, 120, 212));
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(240, 242, 245));
        header.setForeground(new Color(52, 73, 94));
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = topicTable.getSelectedRow();
                if (selectedRow != -1) {
                    selectedTopicId = (int) tableModel.getValueAt(selectedRow, 0);
                    nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
                }
            }
        });
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(new Color(240, 242, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(statsLabel);

        return panel;
    }

    private void updateStats() {
        int totalTopics = topicService.getAllTopics().size();
        statsLabel.setText(String.format("📊 Total Topics: %d", totalTopics));
    }

    private void addTopic() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showErrorDialog("Please enter a topic name!");
            return;
        }

        if (topicService.addTopic(name)) {
            showSuccessDialog("✅ Topic added successfully!");
            clearForm();
            refreshTopicTable();
            updateStats();
        } else {
            showErrorDialog("❌ Failed to add topic! Topic might already exist.");
        }
    }

    private void updateTopic() {
        if (selectedTopicId == -1) {
            showErrorDialog("Please select a topic to update!");
            return;
        }

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showErrorDialog("Please enter a topic name!");
            return;
        }

        if (topicService.updateTopic(selectedTopicId, name)) {
            showSuccessDialog("✅ Topic updated successfully!");
            clearForm();
            refreshTopicTable();
            updateStats();
        } else {
            showErrorDialog("❌ Failed to update topic!");
        }
    }

    private void deleteTopic() {
        if (selectedTopicId == -1) {
            showErrorDialog("Please select a topic to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ Are you sure you want to delete this topic?\nQuestions under this topic will also be affected!",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (topicService.deleteTopic(selectedTopicId)) {
                showSuccessDialog("✅ Topic deleted successfully!");
                clearForm();
                refreshTopicTable();
                updateStats();
            } else {
                showErrorDialog("❌ Failed to delete topic!");
            }
        }
    }

    private void refreshTopicTable() {
        tableModel.setRowCount(0);
        List<Topic> topics = topicService.getAllTopics();
        for (Topic topic : topics) {
            tableModel.addRow(new Object[]{
                    topic.getTopicId(),
                    topic.getTopicName(),
                    "—" // You can add question count here if needed
            });
        }
    }

    private void searchTopics() {
        String searchTerm = searchField.getText().toLowerCase();
        tableModel.setRowCount(0);
        List<Topic> topics = topicService.getAllTopics();

        for (Topic topic : topics) {
            if (topic.getTopicName().toLowerCase().contains(searchTerm)) {
                tableModel.addRow(new Object[]{
                        topic.getTopicId(),
                        topic.getTopicName(),
                        "—"
                });
            }
        }
    }

    private void clearForm() {
        nameField.setText("");
        searchField.setText("");
        selectedTopicId = -1;
        topicTable.clearSelection();
        refreshTopicTable();
    }

    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}