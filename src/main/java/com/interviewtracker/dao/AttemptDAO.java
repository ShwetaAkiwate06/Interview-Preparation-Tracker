package com.interviewtracker.dao;

import com.interviewtracker.config.DBConnection;
import com.interviewtracker.model.Attempt;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttemptDAO {

    public boolean addAttempt(Attempt attempt) {
        String sql = "INSERT INTO Attempts (user_id, question_id, status, time_taken) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, attempt.getUserId());
            pstmt.setInt(2, attempt.getQuestionId());
            pstmt.setString(3, attempt.getStatus());
            pstmt.setInt(4, attempt.getTimeTaken());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    attempt.setAttemptId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Attempt getAttemptById(int attemptId) {
        String sql = "SELECT * FROM Attempts WHERE attempt_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, attemptId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Attempt attempt = new Attempt();
                attempt.setAttemptId(rs.getInt("attempt_id"));
                attempt.setUserId(rs.getInt("user_id"));
                attempt.setQuestionId(rs.getInt("question_id"));
                attempt.setStatus(rs.getString("status"));
                attempt.setTimeTaken(rs.getInt("time_taken"));
                attempt.setAttemptDate(rs.getTimestamp("attempt_date"));
                return attempt;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Attempt> getAttemptsByUser(int userId) {
        List<Attempt> attempts = new ArrayList<>();
        String sql = "SELECT * FROM Attempts WHERE user_id = ? ORDER BY attempt_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Attempt attempt = new Attempt();
                attempt.setAttemptId(rs.getInt("attempt_id"));
                attempt.setUserId(rs.getInt("user_id"));
                attempt.setQuestionId(rs.getInt("question_id"));
                attempt.setStatus(rs.getString("status"));
                attempt.setTimeTaken(rs.getInt("time_taken"));
                attempt.setAttemptDate(rs.getTimestamp("attempt_date"));
                attempts.add(attempt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attempts;
    }

    public List<Attempt> getAttemptsByQuestion(int questionId) {
        List<Attempt> attempts = new ArrayList<>();
        String sql = "SELECT * FROM Attempts WHERE question_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Attempt attempt = new Attempt();
                attempt.setAttemptId(rs.getInt("attempt_id"));
                attempt.setUserId(rs.getInt("user_id"));
                attempt.setQuestionId(rs.getInt("question_id"));
                attempt.setStatus(rs.getString("status"));
                attempt.setTimeTaken(rs.getInt("time_taken"));
                attempt.setAttemptDate(rs.getTimestamp("attempt_date"));
                attempts.add(attempt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attempts;
    }

    public boolean updateAttempt(Attempt attempt) {
        String sql = "UPDATE Attempts SET status = ?, time_taken = ? WHERE attempt_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, attempt.getStatus());
            pstmt.setInt(2, attempt.getTimeTaken());
            pstmt.setInt(3, attempt.getAttemptId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteAttempt(int attemptId) {
        String sql = "DELETE FROM Attempts WHERE attempt_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, attemptId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getSuccessRateByUser(int userId) {
        String sql = "SELECT COUNT(*) as total, SUM(CASE WHEN status = 'Pass' THEN 1 ELSE 0 END) as passed FROM Attempts WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                int passed = rs.getInt("passed");
                if (total > 0) {
                    return (passed * 100.0) / total;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}