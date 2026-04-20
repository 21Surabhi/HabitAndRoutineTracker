package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DBSetup {

    public static void initialize() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            System.err.println("Cannot initialize DB: no connection.");
            return;
        }

        try (Statement stmt = conn.createStatement()) {

            // Users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "userId   INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name     TEXT NOT NULL, "
                    + "email    TEXT NOT NULL UNIQUE, "
                    + "password TEXT NOT NULL"
                    + ");");

            // Insert default admin user if not present
            stmt.execute("INSERT OR IGNORE INTO users (userId, name, email, password) "
                    + "VALUES (1, 'Admin', 'admin@habit.com', 'admin');");

            // Habits table
            stmt.execute("CREATE TABLE IF NOT EXISTS habits ("
                    + "habitId   INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "habitName TEXT    NOT NULL, "
                    + "category  TEXT    NOT NULL, "
                    + "frequency TEXT    NOT NULL, "
                    + "status    TEXT    NOT NULL DEFAULT 'PENDING'"
                    + ");");

            // HabitLog table
            stmt.execute("CREATE TABLE IF NOT EXISTS habit_logs ("
                    + "logId     INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "habitId   INTEGER NOT NULL, "
                    + "logDate   TEXT    NOT NULL, "
                    + "status    INTEGER NOT NULL DEFAULT 1, "
                    + "FOREIGN KEY (habitId) REFERENCES habits(habitId)"
                    + ");");

            // Streak table
            stmt.execute("CREATE TABLE IF NOT EXISTS streaks ("
                    + "habitId       INTEGER PRIMARY KEY, "
                    + "currentStreak INTEGER NOT NULL DEFAULT 0, "
                    + "longestStreak INTEGER NOT NULL DEFAULT 0, "
                    + "FOREIGN KEY (habitId) REFERENCES habits(habitId)"
                    + ");");

            // Reminders table
            stmt.execute("CREATE TABLE IF NOT EXISTS reminders ("
                    + "reminderId   INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "habitId      INTEGER NOT NULL, "
                    + "reminderTime TEXT    NOT NULL, "
                    + "isEnabled    INTEGER NOT NULL DEFAULT 1, "
                    + "FOREIGN KEY (habitId) REFERENCES habits(habitId)"
                    + ");");

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
