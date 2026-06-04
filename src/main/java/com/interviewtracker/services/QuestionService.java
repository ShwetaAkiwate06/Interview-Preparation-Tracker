package com.interviewtracker.services;

import com.interviewtracker.dao.QuestionDAO;
import com.interviewtracker.dao.TopicDAO;
import com.interviewtracker.model.Question;
import com.interviewtracker.model.Topic;
import java.util.List;

public class QuestionService {
    private QuestionDAO questionDAO;
    private TopicDAO topicDAO;

    public QuestionService() {
        this.questionDAO = new QuestionDAO();
        this.topicDAO = new TopicDAO();
    }

    public boolean addQuestion(String title, String difficulty, int topicId) {
        // Validate difficulty
        if (!difficulty.equalsIgnoreCase("Easy") &&
                !difficulty.equalsIgnoreCase("Medium") &&
                !difficulty.equalsIgnoreCase("Hard")) {
            System.out.println("❌ Difficulty must be Easy, Medium, or Hard!");
            return false;
        }

        // Check if topic exists
        Topic topic = topicDAO.getTopicById(topicId);
        if (topic == null) {
            System.out.println("❌ Topic not found!");
            return false;
        }

        Question question = new Question(title, difficulty, topicId);
        return questionDAO.addQuestion(question);
    }

    public Question getQuestionById(int questionId) {
        return questionDAO.getQuestionById(questionId);
    }

    public List<Question> getAllQuestions() {
        return questionDAO.getAllQuestions();
    }

    public List<Question> getQuestionsByTopic(int topicId) {
        return questionDAO.getQuestionsByTopic(topicId);
    }

    public List<Question> getQuestionsByDifficulty(String difficulty) {
        return questionDAO.getQuestionsByDifficulty(difficulty);
    }

    public boolean updateQuestion(int questionId, String title, String difficulty, int topicId) {
        Question question = questionDAO.getQuestionById(questionId);
        if (question == null) {
            System.out.println("❌ Question not found!");
            return false;
        }

        question.setTitle(title);
        question.setDifficulty(difficulty);
        question.setTopicId(topicId);
        return questionDAO.updateQuestion(question);
    }

    public boolean deleteQuestion(int questionId) {
        return questionDAO.deleteQuestion(questionId);
    }

    public void displayAllQuestions() {
        List<Question> questions = getAllQuestions();
        if (questions.isEmpty()) {
            System.out.println("No questions found.");
        } else {
            System.out.println("\n❓ All Questions:");
            for (Question question : questions) {
                Topic topic = topicDAO.getTopicById(question.getTopicId());
                String topicName = (topic != null) ? topic.getTopicName() : "Unknown";
                System.out.println(question + " | Topic: " + topicName);
            }
        }
    }
}