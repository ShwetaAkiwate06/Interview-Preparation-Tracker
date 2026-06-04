package com.interviewtracker.services;

import com.interviewtracker.dao.AttemptDAO;
import com.interviewtracker.dao.QuestionDAO;
import com.interviewtracker.dao.UserDAO;
import com.interviewtracker.model.Attempt;
import com.interviewtracker.model.Question;
import com.interviewtracker.model.User;
import java.util.List;

public class AttemptService {
    private AttemptDAO attemptDAO;
    private UserDAO userDAO;
    private QuestionDAO questionDAO;

    public AttemptService() {
        this.attemptDAO = new AttemptDAO();
        this.userDAO = new UserDAO();
        this.questionDAO = new QuestionDAO();
    }

    public boolean logAttempt(int userId, int questionId, String status, int timeTaken) {
        // Validate user
        User user = userDAO.getUserById(userId);
        if (user == null) {
            System.out.println("❌ User not found!");
            return false;
        }

        // Validate question
        Question question = questionDAO.getQuestionById(questionId);
        if (question == null) {
            System.out.println("❌ Question not found!");
            return false;
        }

        // Validate status
        if (!status.equalsIgnoreCase("Pass") &&
                !status.equalsIgnoreCase("Fail") &&
                !status.equalsIgnoreCase("Pending")) {
            System.out.println("❌ Status must be Pass, Fail, or Pending!");
            return false;
        }

        Attempt attempt = new Attempt(userId, questionId, status, timeTaken);
        return attemptDAO.addAttempt(attempt);
    }

    public List<Attempt> getUserAttempts(int userId) {
        return attemptDAO.getAttemptsByUser(userId);
    }

    public double getUserSuccessRate(int userId) {
        return attemptDAO.getSuccessRateByUser(userId);
    }

    public void displayUserStats(int userId) {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            System.out.println("❌ User not found!");
            return;
        }

        List<Attempt> attempts = getUserAttempts(userId);
        double successRate = getUserSuccessRate(userId);

        System.out.println("\n📊 Statistics for " + user.getName() + ":");
        System.out.println("Total attempts: " + attempts.size());
        System.out.printf("Success rate: %.2f%%\n", successRate);

        if (!attempts.isEmpty()) {
            System.out.println("\nRecent attempts:");
            for (int i = 0; i < Math.min(5, attempts.size()); i++) {
                Attempt attempt = attempts.get(i);
                Question question = questionDAO.getQuestionById(attempt.getQuestionId());
                System.out.println("  - " + (question != null ? question.getTitle() : "Unknown") +
                        " | Status: " + attempt.getStatus() +
                        " | Time: " + attempt.getTimeTaken() + "s");
            }
        }
    }
}