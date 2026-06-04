# Interview Preparation Tracker

Simple Java JDBC mini project for tracking interview preparation questions and attempts.

## Project Structure

```text
InterviewTracker/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── interviewtracker/
                    ├── Main.java
                    ├── dao/
                    │   ├── AttemptDAO.java
                    │   ├── QuestionDAO.java
                    │   ├── TopicDAO.java
                    │   └── UserDAO.java
                    ├── model/
                    │   ├── Attempt.java
                    │   ├── Question.java
                    │   ├── Topic.java
                    │   └── User.java
                    └── util/
                        └── DBConnection.java
```

## Packages

- `com.interviewtracker`: application entry point.
- `com.interviewtracker.model`: Java classes that represent database tables.
- `com.interviewtracker.dao`: JDBC classes that run SQL queries.
- `com.interviewtracker.util`: shared database connection helper.

## MySQL Dependency

The MySQL Connector/J dependency is already added in `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.7.0</version>
</dependency>
```

## Database Configuration

Update this file with your MySQL username, password, and database name:

```text
src/main/java/com/interviewtracker/util/DBConnection.java
```

Default values used:

```java
private static final String URL = "jdbc:mysql://localhost:3306/interview_tracker";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_mysql_password";
```

## Where To Place Files In IntelliJ

1. Open the `InterviewTracker` folder in IntelliJ.
2. Keep `pom.xml` in the project root.
3. Put all Java files under `src/main/java`.
4. Right-click `src/main/java`, choose `New > Package`, and create:
   - `com.interviewtracker`
   - `com.interviewtracker.model`
   - `com.interviewtracker.dao`
   - `com.interviewtracker.util`
5. Place each class inside the matching package folder shown in the structure above.
6. Open the Maven tool window and reload the project so IntelliJ downloads MySQL Connector/J.
7. Run `Main.java`.

