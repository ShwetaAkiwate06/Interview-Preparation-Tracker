package com.interviewtracker.services;

import com.interviewtracker.dao.TopicDAO;
import com.interviewtracker.model.Topic;
import java.util.List;

public class TopicService {
    private TopicDAO topicDAO;

    public TopicService() {
        this.topicDAO = new TopicDAO();
    }

    public boolean addTopic(String topicName) {
        if (topicName == null || topicName.trim().isEmpty()) {
            System.out.println("❌ Topic name cannot be empty!");
            return false;
        }

        Topic topic = new Topic(topicName);
        return topicDAO.addTopic(topic);
    }

    public Topic getTopicById(int topicId) {
        return topicDAO.getTopicById(topicId);
    }

    public List<Topic> getAllTopics() {
        return topicDAO.getAllTopics();
    }

    public boolean updateTopic(int topicId, String newName) {
        Topic topic = topicDAO.getTopicById(topicId);
        if (topic == null) {
            System.out.println("❌ Topic not found!");
            return false;
        }

        topic.setTopicName(newName);
        return topicDAO.updateTopic(topic);
    }

    public boolean deleteTopic(int topicId) {
        return topicDAO.deleteTopic(topicId);
    }

    public void displayAllTopics() {
        List<Topic> topics = getAllTopics();
        if (topics.isEmpty()) {
            System.out.println("No topics found.");
        } else {
            System.out.println("\n📚 Available Topics:");
            for (Topic topic : topics) {
                System.out.println(topic);
            }
        }
    }
}