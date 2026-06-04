package com.interviewtracker.ui;

import com.interviewtracker.model.Question;
import com.interviewtracker.model.Topic;
import com.interviewtracker.model.User;
import com.interviewtracker.services.AttemptService;
import com.interviewtracker.services.QuestionService;
import com.interviewtracker.services.TopicService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class PracticePanel extends JPanel {
    private User currentUser;
    private QuestionService questionService;
    private TopicService topicService;
    private AttemptService attemptService;

    private JComboBox<String> topicCombo;
    private JComboBox<String> difficultyCombo;
    private JTextArea questionArea;
    private JButton startButton, submitButton, nextButton;
    private JTextField answerField;
    private JLabel timerLabel, questionNumberLabel;
    private List<Question> currentQuestions;
    private int currentQuestionIndex = 0;
    private Timer timer;
    private int timeRemaining = 0;

    public PracticePanel(User user) {
        this.currentUser = user;
        this.questionService = new QuestionService();
        this.topicService = new TopicService();
        this.attemptService = new AttemptService();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        setupPracticeMode();
    }

    private void setupPracticeMode() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 226, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Header
        JLabel titleLabel = new JLabel("🎯 Practice Mode");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(52, 73, 94));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Selection Panel
        JPanel selectionPanel = createSelectionPanel();
        mainPanel.add(selectionPanel, BorderLayout.CENTER);

        // Question Panel (initially hidden)
        JPanel questionPanel = createQuestionPanel();
        mainPanel.add(questionPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Select Topic:"), gbc);
        gbc.gridx = 1;
        topicCombo = new JComboBox<>();
        topicCombo.addItem("All Topics");
        List<Topic> topics = topicService.getAllTopics();
        for (Topic topic : topics) {
            topicCombo.addItem(topic.getTopicName());
        }
        topicCombo.setPreferredSize(new Dimension(200, 35));
        panel.add(topicCombo, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("Difficulty:"), gbc);
        gbc.gridx = 3;
        difficultyCombo = new JComboBox<>(new String[]{"All", "Easy", "Medium", "Hard"});
        difficultyCombo.setPreferredSize(new Dimension(150, 35));
        panel.add(difficultyCombo, gbc);

        gbc.gridx = 4;
        startButton = new JButton("🚀 Start Practice");
        startButton.setBackground(new Color(40, 167, 69));
        startButton.setForeground(Color.WHITE);
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        startButton.addActionListener(e -> startPractice());
        panel.add(startButton, gbc);

        return panel;
    }

    private JPanel createQuestionPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createTitledBorder("Current Question"));
        panel.setVisible(false);

        // Timer and question number
        JPanel topPanel = new JPanel(new BorderLayout());
        timerLabel = new JLabel("⏱️ Time: --:--");
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        questionNumberLabel = new JLabel("Question 0/0");
        questionNumberLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        topPanel.add(questionNumberLabel, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);

        // Question area
        questionArea = new JTextArea();
        questionArea.setEditable(false);
        questionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setRows(5);
        JScrollPane scrollPane = new JScrollPane(questionArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Answer area
        JPanel answerPanel = new JPanel(new BorderLayout(10, 10));
        answerPanel.add(new JLabel("Your Answer (simulated):"), BorderLayout.NORTH);
        answerField = new JTextField();
        answerField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        answerPanel.add(answerField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        submitButton = new JButton("✅ Submit Answer");
        nextButton = new JButton("⏭️ Next Question");

        submitButton.addActionListener(e -> submitAnswer());
        nextButton.addActionListener(e -> nextQuestion());

        buttonPanel.add(submitButton);
        buttonPanel.add(nextButton);
        answerPanel.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(answerPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void startPractice() {
        String selectedTopic = (String) topicCombo.getSelectedItem();
        String selectedDifficulty = (String) difficultyCombo.getSelectedItem();

        // Load questions based on filters
        if (selectedTopic.equals("All Topics")) {
            currentQuestions = questionService.getAllQuestions();
        } else {
            List<Topic> topics = topicService.getAllTopics();
            int topicId = -1;
            for (Topic topic : topics) {
                if (topic.getTopicName().equals(selectedTopic)) {
                    topicId = topic.getTopicId();
                    break;
                }
            }
            currentQuestions = questionService.getQuestionsByTopic(topicId);
        }

        // Filter by difficulty
        if (!selectedDifficulty.equals("All")) {
            currentQuestions.removeIf(q -> !q.getDifficulty().equals(selectedDifficulty));
        }

        if (currentQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions found for selected criteria!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentQuestionIndex = 0;
        displayCurrentQuestion();

        // Show question panel
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                if (panel.getComponentCount() > 1 && panel.getComponent(1) instanceof JPanel) {
                    // Find the question panel
                    for (Component child : panel.getComponents()) {
                        if (child instanceof JPanel && ((JPanel) child).getBorder() instanceof javax.swing.border.TitledBorder) {
                            child.setVisible(true);
                        }
                    }
                }
            }
        }
    }

    private void displayCurrentQuestion() {
        if (currentQuestionIndex < currentQuestions.size()) {
            Question question = currentQuestions.get(currentQuestionIndex);
            questionArea.setText("Question " + (currentQuestionIndex + 1) + ": " + question.getTitle() +
                    "\n\nDifficulty: " + question.getDifficulty() +
                    "\n\nWrite your solution approach:");
            questionNumberLabel.setText("Question " + (currentQuestionIndex + 1) + "/" + currentQuestions.size());
            answerField.setText("");

            // Start timer for this question (5 minutes by default)
            if (timer != null) {
                timer.stop();
            }
            timeRemaining = 300; // 5 minutes
            updateTimerDisplay();
            timer = new Timer(1000, e -> updateTimer());
            timer.start();
        } else {
            finishPractice();
        }
    }

    private void updateTimer() {
        if (timeRemaining > 0) {
            timeRemaining--;
            updateTimerDisplay();
        } else {
            timer.stop();
            JOptionPane.showMessageDialog(this, "Time's up! Moving to next question.", "Time's Up", JOptionPane.WARNING_MESSAGE);
            nextQuestion();
        }
    }

    private void updateTimerDisplay() {
        int minutes = timeRemaining / 60;
        int seconds = timeRemaining % 60;
        timerLabel.setText(String.format("⏱️ Time: %02d:%02d", minutes, seconds));
    }

    private void submitAnswer() {
        String answer = answerField.getText().trim();
        if (answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please write your answer approach!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // In a real app, you'd evaluate the answer
        // For now, we'll just mark as pass
        String status = JOptionPane.showInputDialog(this,
                "Did you solve this question correctly?\nEnter 'Pass' or 'Fail':",
                "Evaluate Answer",
                JOptionPane.QUESTION_MESSAGE);

        if (status != null && (status.equalsIgnoreCase("Pass") || status.equalsIgnoreCase("Fail"))) {
            int timeTaken = 300 - timeRemaining;
            attemptService.logAttempt(currentUser.getUserId(),
                    currentQuestions.get(currentQuestionIndex).getQuestionId(),
                    status,
                    timeTaken);

            JOptionPane.showMessageDialog(this, "Answer recorded! " + status + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
            nextQuestion();
        }
    }

    private void nextQuestion() {
        if (timer != null) {
            timer.stop();
        }
        currentQuestionIndex++;
        displayCurrentQuestion();
    }

    private void finishPractice() {
        if (timer != null) {
            timer.stop();
        }
        JOptionPane.showMessageDialog(this, "🎉 Practice session completed!\nGreat job!", "Practice Complete", JOptionPane.INFORMATION_MESSAGE);
        // Hide question panel
        for (Component comp : getComponents()) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                for (Component child : panel.getComponents()) {
                    if (child instanceof JPanel && ((JPanel) child).getBorder() instanceof javax.swing.border.TitledBorder) {
                        child.setVisible(false);
                    }
                }
            }
        }
    }
}
