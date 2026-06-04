package com.interviewtracker.model;

import java.sql.Timestamp;

public class Attempt {
    private int attemptId;
    private int userId;
    private int questionId;
    private String status; // Pass, Fail, Pending
    private int timeTaken; // in seconds
    private Timestamp attemptDate;

    public Attempt() {}

    public Attempt(int userId, int questionId, String status, int timeTaken) {
        this.userId = userId;
        this.questionId = questionId;
        this.status = status;
        this.timeTaken = timeTaken;
    }

    public int getAttemptId() { return attemptId; }
    public void setAttemptId(int attemptId) { this.attemptId = attemptId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTimeTaken() { return timeTaken; }
    public void setTimeTaken(int timeTaken) { this.timeTaken = timeTaken; }

    public Timestamp getAttemptDate() { return attemptDate; }
    public void setAttemptDate(Timestamp attemptDate) { this.attemptDate = attemptDate; }

    @Override
    public String toString() {
        return "Attempt{attemptId=" + attemptId + ", userId=" + userId + ", questionId=" + questionId +
                ", status='" + status + "', timeTaken=" + timeTaken + "s}";
    }
}