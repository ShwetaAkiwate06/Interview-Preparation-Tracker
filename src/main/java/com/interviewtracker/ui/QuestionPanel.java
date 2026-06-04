package com.interviewtracker.ui;

import com.interviewtracker.model.Question;
import com.interviewtracker.model.Topic;
import com.interviewtracker.services.QuestionService;
import com.interviewtracker.services.TopicService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class QuestionPanel extends JPanel {
    private JTable questionTable;
    private DefaultTableModel tableModel;
    private QuestionService questionService;
    private TopicService topicService;

    private JTextField titleField, searchField;
    private JComboBox<String> difficultyCombo;
    private JComboBox<String> topicCombo;
    private JComboBox<String> filterTopicCombo;
    private JComboBox<String> filterDifficultyCombo;
    private JButton addButton, updateButton, deleteButton, refreshButton, clearButton, filterButton;
    private int selectedQuestionId = -1;
    private JLabel statsLabel;

    public QuestionPanel() {
        questionService = new QuestionService();
        topicService = new TopicService();
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        initComponents();
        setupLayout();
        refreshQuestionTable();
        loadTopics();
        updateStats();
    }

    private void initComponents() {
        titleField = createStyledTextField();
        searchField = createStyledTextField();

        difficultyCombo = createStyledComboBox(new String[]{"Easy", "Medium", "Hard"});
        topicCombo = createStyledComboBox(new String[]{});
        filterTopicCombo = createStyledComboBox(new String[]{"All Topics"});
        filterDifficultyCombo = createStyledComboBox(new String[]{"All", "Easy", "Medium", "Hard"});

        addButton = createStyledButton("➕ Add Question", new Color(40, 167, 69));
        updateButton = createStyledButton("✏️ Update Question", new Color(0, 123, 255));
        deleteButton = createStyledButton("🗑️ Delete Question", new Color(220, 53, 69));
        refreshButton = createStyledButton("🔄 Refresh", new Color(108, 117, 125));
        clearButton = createStyledButton("🗑️ Clear Form", new Color(108, 117, 125));
        filterButton = createStyledButton("🔍 Apply Filter", new Color(23, 162, 184));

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

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setPreferredSize(new Dimension(150, 35));
        return combo;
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

        JPanel filterPanel = createFilterPanel();
        add(filterPanel, BorderLayout.CENTER);

        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.SOUTH);

        JPanel statsPanel = createStatsPanel();
        add(statsPanel, BorderLayout.AFTER_LAST_LINE);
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
        JLabel titleLabel = new JLabel("❓ Question Management");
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

        // Question Title
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel titleLabel2 = new JLabel("📝 Question Title");
        titleLabel2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(titleLabel2, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        panel.add(titleField, gbc);

        // Difficulty
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel diffLabel = new JLabel("⭐ Difficulty");
        diffLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(diffLabel, gbc);

        gbc.gridx = 1;
        panel.add(difficultyCombo, gbc);

        // Topic
        gbc.gridx = 2;
        JLabel topicLabel = new JLabel("📚 Topic");
        topicLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(topicLabel, gbc);

        gbc.gridx = 3;
        panel.add(topicCombo, gbc);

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
        addButton.addActionListener(e -> addQuestion());
        updateButton.addActionListener(e -> updateQuestion());
        deleteButton.addActionListener(e -> deleteQuestion());
        refreshButton.addActionListener(e -> refreshQuestionTable());
        clearButton.addActionListener(e -> clearForm());

        return panel;
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(new Color(240, 242, 245));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        panel.add(new JLabel("🔍 Filter by:"));
        panel.add(filterTopicCombo);
        panel.add(filterDifficultyCombo);
        panel.add(filterButton);
        panel.add(new JLabel("🔎 Search:"));
        searchField.setPreferredSize(new Dimension(200, 30));
        panel.add(searchField);

        filterButton.addActionListener(e -> applyFilter());
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                applyFilter();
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

        String[] columns = {"ID", "Question Title", "Difficulty", "Topic"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        questionTable = new JTable(tableModel);
        styleTable(questionTable);

        JScrollPane scrollPane = new JScrollPane(questionTable);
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
                int selectedRow = questionTable.getSelectedRow();
                if (selectedRow != -1) {
                    selectedQuestionId = (int) tableModel.getValueAt(selectedRow, 0);
                    titleField.setText((String) tableModel.getValueAt(selectedRow, 1));
                    difficultyCombo.setSelectedItem((String) tableModel.getValueAt(selectedRow, 2));
                    String topicName = (String) tableModel.getValueAt(selectedRow, 3);
                    topicCombo.setSelectedItem(topicName);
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

    private void loadTopics() {
        List<Topic> topics = topicService.getAllTopics();
        topicCombo.removeAllItems();
        filterTopicCombo.removeAllItems();

        filterTopicCombo.addItem("All Topics");

        for (Topic topic : topics) {
            topicCombo.addItem(topic.getTopicName());
            filterTopicCombo.addItem(topic.getTopicName());
        }
    }

    private void updateStats() {
        int totalQuestions = questionService.getAllQuestions().size();
        statsLabel.setText(String.format("📊 Total Questions: %d", totalQuestions));
    }

    private void addQuestion() {
        String title = titleField.getText().trim();
        String difficulty = (String) difficultyCombo.getSelectedItem();
        String topicName = (String) topicCombo.getSelectedItem();

        if (title.isEmpty() || topicName == null) {
            showErrorDialog("Please fill all fields!");
            return;
        }

        List<Topic> topics = topicService.getAllTopics();
        int topicId = -1;
        for (Topic topic : topics) {
            if (topic.getTopicName().equals(topicName)) {
                topicId = topic.getTopicId();
                break;
            }
        }

        if (questionService.addQuestion(title, difficulty, topicId)) {
            showSuccessDialog("✅ Question added successfully!");
            clearForm();
            refreshQuestionTable();
            loadTopics();
            updateStats();
        } else {
            showErrorDialog("❌ Failed to add question!");
        }
    }

    private void updateQuestion() {
        if (selectedQuestionId == -1) {
            showErrorDialog("Please select a question to update!");
            return;
        }

        String title = titleField.getText().trim();
        String difficulty = (String) difficultyCombo.getSelectedItem();
        String topicName = (String) topicCombo.getSelectedItem();

        if (title.isEmpty() || topicName == null) {
            showErrorDialog("Please fill all fields!");
            return;
        }

        List<Topic> topics = topicService.getAllTopics();
        int topicId = -1;
        for (Topic topic : topics) {
            if (topic.getTopicName().equals(topicName)) {
                topicId = topic.getTopicId();
                break;
            }
        }

        if (questionService.updateQuestion(selectedQuestionId, title, difficulty, topicId)) {
            showSuccessDialog("✅ Question updated successfully!");
            clearForm();
            refreshQuestionTable();
            updateStats();
        } else {
            showErrorDialog("❌ Failed to update question!");
        }
    }

    private void deleteQuestion() {
        if (selectedQuestionId == -1) {
            showErrorDialog("Please select a question to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "⚠️ Are you sure you want to delete this question?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (questionService.deleteQuestion(selectedQuestionId)) {
                showSuccessDialog("✅ Question deleted successfully!");
                clearForm();
                refreshQuestionTable();
                updateStats();
            } else {
                showErrorDialog("❌ Failed to delete question!");
            }
        }
    }

    private void refreshQuestionTable() {
        tableModel.setRowCount(0);
        List<Question> questions = questionService.getAllQuestions();

        for (Question question : questions) {
            Topic topic = topicService.getTopicById(question.getTopicId());
            String topicName = (topic != null) ? topic.getTopicName() : "Unknown";

            tableModel.addRow(new Object[]{
                    question.getQuestionId(),
                    question.getTitle(),
                    question.getDifficulty(),
                    topicName
            });
        }
    }

    private void applyFilter() {
        String selectedTopic = (String) filterTopicCombo.getSelectedItem();
        String selectedDifficulty = (String) filterDifficultyCombo.getSelectedItem();
        String searchTerm = searchField.getText().toLowerCase();

        tableModel.setRowCount(0);
        List<Question> questions = questionService.getAllQuestions();

        for (Question question : questions) {
            Topic topic = topicService.getTopicById(question.getTopicId());
            String topicName = (topic != null) ? topic.getTopicName() : "Unknown";

            // Apply filters
            boolean topicMatch = selectedTopic.equals("All Topics") || topicName.equals(selectedTopic);
            boolean difficultyMatch = selectedDifficulty.equals("All") || question.getDifficulty().equals(selectedDifficulty);
            boolean searchMatch = searchTerm.isEmpty() ||
                    question.getTitle().toLowerCase().contains(searchTerm) ||
                    topicName.toLowerCase().contains(searchTerm);

            if (topicMatch && difficultyMatch && searchMatch) {
                tableModel.addRow(new Object[]{
                        question.getQuestionId(),
                        question.getTitle(),
                        question.getDifficulty(),
                        topicName
                });
            }
        }
    }

    private void clearForm() {
        titleField.setText("");
        searchField.setText("");
        difficultyCombo.setSelectedIndex(0);
        if (topicCombo.getItemCount() > 0) {
            topicCombo.setSelectedIndex(0);
        }
        filterTopicCombo.setSelectedIndex(0);
        filterDifficultyCombo.setSelectedIndex(0);
        selectedQuestionId = -1;
        questionTable.clearSelection();
        refreshQuestionTable();
    }

    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}