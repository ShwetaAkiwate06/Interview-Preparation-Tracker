package com.interviewtracker;
import com.interviewtracker.ui.LoginFrame;
import javax.swing.SwingUtilities;
import com.interviewtracker.config.DBConnection;
import com.interviewtracker.model.Attempt;
import com.interviewtracker.model.Question;
import com.interviewtracker.model.Topic;
import com.interviewtracker.model.User;
import com.interviewtracker.services.*;
import java.util.List;
import java.util.Scanner;
import com.formdev.flatlaf.FlatLightLaf;

public class Main {
    private static final String MENU_SEPARATOR = "==================================================";
    private static UserService userService = new UserService();
    private static TopicService topicService = new TopicService();
    private static QuestionService questionService = new QuestionService();
    private static AttemptService attemptService = new AttemptService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });

        // Test database connection
        DBConnection.testConnection();

        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    userMenu();
                    break;
                case 2:
                    topicMenu();
                    break;
                case 3:
                    questionMenu();
                    break;
                case 4:
                    attemptMenu();
                    break;
                case 5:
                    System.out.println("Thank you for using Interview Preparation Tracker!");
                    DBConnection.closeConnection();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n" + MENU_SEPARATOR);
        System.out.println("📚 INTERVIEW PREPARATION TRACKER");
        System.out.println(MENU_SEPARATOR);
        System.out.println("1. 👤 User Management");
        System.out.println("2. 📚 Topic Management");
        System.out.println("3. ❓ Question Management");
        System.out.println("4. 📝 Attempt Management");
        System.out.println("5. 🚪 Exit");
        System.out.println(MENU_SEPARATOR);
    }

    private static void userMenu() {
        while (true) {
            System.out.println("\n--- USER MANAGEMENT ---");
            System.out.println("1. Register New User");
            System.out.println("2. View All Users");
            System.out.println("3. View User Details");
            System.out.println("4. Update User");
            System.out.println("5. Delete User");
            System.out.println("6. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.print("Enter name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String password = scanner.nextLine();
                    if (userService.registerUser(name, email, password)) {
                        System.out.println("✅ User registered successfully!");
                    }
                    break;
                case 2:
                    userService.displayAllUsers();
                    break;
                case 3:
                    int userId = getIntInput("Enter user ID: ");
                    User user = userService.getUserById(userId);
                    if (user != null) {
                        System.out.println(user);
                    } else {
                        System.out.println("❌ User not found!");
                    }
                    break;
                case 4:
                    userId = getIntInput("Enter user ID to update: ");
                    System.out.print("Enter new name: ");
                    String newName = scanner.nextLine();
                    System.out.print("Enter new email: ");
                    String newEmail = scanner.nextLine();
                    if (userService.updateUser(userId, newName, newEmail)) {
                        System.out.println("✅ User updated successfully!");
                    }
                    break;
                case 5:
                    userId = getIntInput("Enter user ID to delete: ");
                    if (userService.deleteUser(userId)) {
                        System.out.println("✅ User deleted successfully!");
                    }
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void topicMenu() {
        while (true) {
            System.out.println("\n--- TOPIC MANAGEMENT ---");
            System.out.println("1. Add New Topic");
            System.out.println("2. View All Topics");
            System.out.println("3. View Topic Details");
            System.out.println("4. Update Topic");
            System.out.println("5. Delete Topic");
            System.out.println("6. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.print("Enter topic name: ");
                    String topicName = scanner.nextLine();
                    if (topicService.addTopic(topicName)) {
                        System.out.println("✅ Topic added successfully!");
                    }
                    break;
                case 2:
                    topicService.displayAllTopics();
                    break;
                case 3:
                    int topicId = getIntInput("Enter topic ID: ");
                    Topic topic = topicService.getTopicById(topicId);
                    if (topic != null) {
                        System.out.println(topic);
                    } else {
                        System.out.println("❌ Topic not found!");
                    }
                    break;
                case 4:
                    topicId = getIntInput("Enter topic ID to update: ");
                    System.out.print("Enter new topic name: ");
                    String newName = scanner.nextLine();
                    if (topicService.updateTopic(topicId, newName)) {
                        System.out.println("✅ Topic updated successfully!");
                    }
                    break;
                case 5:
                    topicId = getIntInput("Enter topic ID to delete: ");
                    if (topicService.deleteTopic(topicId)) {
                        System.out.println("✅ Topic deleted successfully!");
                    }
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void questionMenu() {
        while (true) {
            System.out.println("\n--- QUESTION MANAGEMENT ---");
            System.out.println("1. Add New Question");
            System.out.println("2. View All Questions");
            System.out.println("3. View Questions by Topic");
            System.out.println("4. View Questions by Difficulty");
            System.out.println("5. Update Question");
            System.out.println("6. Delete Question");
            System.out.println("7. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.print("Enter question title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter difficulty (Easy/Medium/Hard): ");
                    String difficulty = scanner.nextLine();
                    int topicId = getIntInput("Enter topic ID: ");
                    if (questionService.addQuestion(title, difficulty, topicId)) {
                        System.out.println("✅ Question added successfully!");
                    }
                    break;
                case 2:
                    questionService.displayAllQuestions();
                    break;
                case 3:
                    topicId = getIntInput("Enter topic ID: ");
                    List<Question> questions = questionService.getQuestionsByTopic(topicId);
                    if (questions.isEmpty()) {
                        System.out.println("No questions found for this topic.");
                    } else {
                        System.out.println("\nQuestions for Topic ID " + topicId + ":");
                        questions.forEach(System.out::println);
                    }
                    break;
                case 4:
                    System.out.print("Enter difficulty (Easy/Medium/Hard): ");
                    difficulty = scanner.nextLine();
                    questions = questionService.getQuestionsByDifficulty(difficulty);
                    if (questions.isEmpty()) {
                        System.out.println("No questions found with this difficulty.");
                    } else {
                        System.out.println("\n" + difficulty + " Questions:");
                        questions.forEach(System.out::println);
                    }
                    break;
                case 5:
                    int qId = getIntInput("Enter question ID to update: ");
                    System.out.print("Enter new title: ");
                    String newTitle = scanner.nextLine();
                    System.out.print("Enter new difficulty: ");
                    String newDifficulty = scanner.nextLine();
                    int newTopicId = getIntInput("Enter new topic ID: ");
                    if (questionService.updateQuestion(qId, newTitle, newDifficulty, newTopicId)) {
                        System.out.println("✅ Question updated successfully!");
                    }
                    break;
                case 6:
                    qId = getIntInput("Enter question ID to delete: ");
                    if (questionService.deleteQuestion(qId)) {
                        System.out.println("✅ Question deleted successfully!");
                    }
                    break;
                case 7:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static void attemptMenu() {
        while (true) {
            System.out.println("\n--- ATTEMPT MANAGEMENT ---");
            System.out.println("1. Log New Attempt");
            System.out.println("2. View User Attempts");
            System.out.println("3. View User Statistics");
            System.out.println("4. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    int userId = getIntInput("Enter user ID: ");
                    int questionId = getIntInput("Enter question ID: ");
                    System.out.print("Enter status (Pass/Fail/Pending): ");
                    String status = scanner.nextLine();
                    int timeTaken = getIntInput("Enter time taken (in seconds): ");
                    if (attemptService.logAttempt(userId, questionId, status, timeTaken)) {
                        System.out.println("✅ Attempt logged successfully!");
                    }
                    break;
                case 2:
                    userId = getIntInput("Enter user ID: ");
                    List<Attempt> attempts = attemptService.getUserAttempts(userId);
                    if (attempts.isEmpty()) {
                        System.out.println("No attempts found for this user.");
                    } else {
                        System.out.println("\nAttempts for User ID " + userId + ":");
                        attempts.forEach(System.out::println);
                    }
                    break;
                case 3:
                    userId = getIntInput("Enter user ID: ");
                    attemptService.displayUserStats(userId);
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Invalid input! Please enter a number: ");
            scanner.next();
        }
        int input = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return input;
    }
}
