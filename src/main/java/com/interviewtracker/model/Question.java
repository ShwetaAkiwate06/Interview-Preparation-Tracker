package com.interviewtracker.model;

public class Question {
    private int questionId;
    private String title;
    private String difficulty; // Easy, Medium, Hard
    private int topicId;

    public Question() {}

    public Question(String title, String difficulty, int topicId) {
        this.title = title;
        this.difficulty = difficulty;
        this.topicId = topicId;
    }

    public Question(int questionId, String title, String difficulty, int topicId) {
        this.questionId = questionId;
        this.title = title;
        this.difficulty = difficulty;
        this.topicId = topicId;
    }

    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int getTopicId() { return topicId; }
    public void setTopicId(int topicId) { this.topicId = topicId; }

    @Override
    public String toString() {
        return "Question{questionId=" + questionId + ", title='" + title + "', difficulty='" + difficulty + "'}";
    }
}