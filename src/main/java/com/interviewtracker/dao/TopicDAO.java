package com.interviewtracker.dao;

import com.interviewtracker.config.DBConnection;
import com.interviewtracker.model.Topic;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TopicDAO {

    public boolean addTopic(Topic topic) {
        String sql = "INSERT INTO Topics (topic_name) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, topic.getTopicName());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    topic.setTopicId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Topic getTopicById(int topicId) {
        String sql = "SELECT * FROM Topics WHERE topic_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, topicId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Topic(
                        rs.getInt("topic_id"),
                        rs.getString("topic_name")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Topic> getAllTopics() {
        List<Topic> topics = new ArrayList<>();
        String sql = "SELECT * FROM Topics";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                topics.add(new Topic(
                        rs.getInt("topic_id"),
                        rs.getString("topic_name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return topics;
    }

    public boolean updateTopic(Topic topic) {
        String sql = "UPDATE Topics SET topic_name = ? WHERE topic_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, topic.getTopicName());
            pstmt.setInt(2, topic.getTopicId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTopic(int topicId) {
        String sql = "DELETE FROM Topics WHERE topic_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, topicId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}