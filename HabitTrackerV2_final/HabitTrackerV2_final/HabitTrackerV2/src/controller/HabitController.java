package controller;

import database.DBConnection;
import model.Habit;
import model.HabitLog;
import model.ProgressReport;
import model.Reminder;
import model.Streak;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HabitController {

    // ── CREATE ───────────────────────────────────────────────────────
    public boolean createHabit(String name, String category, String frequency) {
        if (name == null || name.trim().isEmpty()
                || category == null || category.trim().isEmpty()
                || frequency == null || frequency.trim().isEmpty()) return false;

        String sql = "INSERT INTO habits (habitName, category, frequency, status) VALUES (?, ?, ?, 'PENDING')";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, category.trim());
            pstmt.setString(3, frequency.trim());
            pstmt.executeUpdate();

            // Create a streak row for this habit
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int habitId = keys.getInt(1);
                    initStreak(habitId);
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Error creating habit: " + e.getMessage());
            return false;
        }
    }

    // ── READ ALL ─────────────────────────────────────────────────────
    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        String sql = "SELECT habitId, habitName, category, frequency, status FROM habits ORDER BY habitId ASC";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return habits;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                habits.add(new Habit(
                        rs.getInt("habitId"),
                        rs.getString("habitName"),
                        rs.getString("category"),
                        rs.getString("frequency"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching habits: " + e.getMessage());
        }
        return habits;
    }

    // ── UPDATE ───────────────────────────────────────────────────────
    public boolean updateHabit(int habitId, String name, String category, String frequency) {
        if (name == null || name.trim().isEmpty()
                || category == null || category.trim().isEmpty()
                || frequency == null || frequency.trim().isEmpty()) return false;

        String sql = "UPDATE habits SET habitName = ?, category = ?, frequency = ? WHERE habitId = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, category.trim());
            pstmt.setString(3, frequency.trim());
            pstmt.setInt(4, habitId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating habit: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────
    public boolean deleteHabit(int habitId) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try {
            // Delete related logs, streaks, reminders first
            for (String table : new String[]{"habit_logs", "streaks", "reminders"}) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM " + table + " WHERE habitId = ?")) {
                    ps.setInt(1, habitId);
                    ps.executeUpdate();
                }
            }
            // Delete habit
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM habits WHERE habitId = ?")) {
                ps.setInt(1, habitId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error deleting habit: " + e.getMessage());
            return false;
        }
    }

    // ── LOG HABIT COMPLETION ─────────────────────────────────────────
    public boolean logHabitCompletion(int habitId, boolean completed) {
        String today = LocalDate.now().toString();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        // Check if already logged today
        try (PreparedStatement check = conn.prepareStatement(
                "SELECT COUNT(*) FROM habit_logs WHERE habitId = ? AND logDate = ?")) {
            check.setInt(1, habitId);
            check.setString(2, today);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    // Already logged today — update instead
                    try (PreparedStatement upd = conn.prepareStatement(
                            "UPDATE habit_logs SET status = ? WHERE habitId = ? AND logDate = ?")) {
                        upd.setInt(1, completed ? 1 : 0);
                        upd.setInt(2, habitId);
                        upd.setString(3, today);
                        upd.executeUpdate();
                    }
                } else {
                    // New log entry
                    try (PreparedStatement ins = conn.prepareStatement(
                            "INSERT INTO habit_logs (habitId, logDate, status) VALUES (?, ?, ?)")) {
                        ins.setInt(1, habitId);
                        ins.setString(2, today);
                        ins.setInt(3, completed ? 1 : 0);
                        ins.executeUpdate();
                    }
                }
            }

            // Update habit status
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE habits SET status = ? WHERE habitId = ?")) {
                upd.setString(1, completed ? "DONE" : "PENDING");
                upd.setInt(2, habitId);
                upd.executeUpdate();
            }

            // Update streak
            if (completed) {
                increaseStreak(habitId);
            } else {
                resetStreak(habitId);
            }
            return true;

        } catch (SQLException e) {
            System.err.println("Error logging habit: " + e.getMessage());
            return false;
        }
    }

    // ── MARK AS DONE (simple shortcut) ───────────────────────────────
    public boolean markAsDone(int habitId) {
        return logHabitCompletion(habitId, true);
    }

    // ── HABIT HISTORY ────────────────────────────────────────────────
    public List<HabitLog> getHabitHistory(int habitId) {
        List<HabitLog> logs = new ArrayList<>();
        String sql = "SELECT logId, habitId, logDate, status FROM habit_logs WHERE habitId = ? ORDER BY logDate DESC";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return logs;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(new HabitLog(
                            rs.getInt("logId"),
                            rs.getInt("habitId"),
                            LocalDate.parse(rs.getString("logDate")),
                            rs.getInt("status") == 1
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching habit history: " + e.getMessage());
        }
        return logs;
    }

    public List<HabitLog> getAllHistory() {
        List<HabitLog> logs = new ArrayList<>();
        String sql = "SELECT logId, habitId, logDate, status FROM habit_logs ORDER BY logDate DESC";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return logs;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(new HabitLog(
                        rs.getInt("logId"),
                        rs.getInt("habitId"),
                        LocalDate.parse(rs.getString("logDate")),
                        rs.getInt("status") == 1
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all history: " + e.getMessage());
        }
        return logs;
    }

    // ── STREAK ───────────────────────────────────────────────────────
    private void initStreak(int habitId) {
        String sql = "INSERT OR IGNORE INTO streaks (habitId, currentStreak, longestStreak) VALUES (?, 0, 0)";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error initializing streak: " + e.getMessage());
        }
    }

    public void increaseStreak(int habitId) {
        Streak streak = getStreak(habitId);
        if (streak == null) { initStreak(habitId); streak = getStreak(habitId); }
        if (streak == null) return;
        streak.increaseStreak();
        saveStreak(habitId, streak.getCurrentStreak(), streak.getLongestStreak());
    }

    public void resetStreak(int habitId) {
        saveStreak(habitId, 0, getStreak(habitId) != null ? getStreak(habitId).getLongestStreak() : 0);
    }

    public Streak getStreak(int habitId) {
        String sql = "SELECT currentStreak, longestStreak FROM streaks WHERE habitId = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return null;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Streak(habitId, rs.getInt("currentStreak"), rs.getInt("longestStreak"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting streak: " + e.getMessage());
        }
        return null;
    }

    private void saveStreak(int habitId, int current, int longest) {
        String sql = "INSERT INTO streaks (habitId, currentStreak, longestStreak) VALUES (?, ?, ?) "
                   + "ON CONFLICT(habitId) DO UPDATE SET currentStreak = ?, longestStreak = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitId);
            pstmt.setInt(2, current);
            pstmt.setInt(3, longest);
            pstmt.setInt(4, current);
            pstmt.setInt(5, longest);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving streak: " + e.getMessage());
        }
    }

    // ── REMINDER ─────────────────────────────────────────────────────
    public boolean setReminder(int habitId, String time) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        // Upsert reminder
        String sql = "INSERT INTO reminders (habitId, reminderTime, isEnabled) VALUES (?, ?, 1) "
                   + "ON CONFLICT(habitId) DO UPDATE SET reminderTime = ?, isEnabled = 1";
        // Note: reminders table has no unique on habitId by default, so insert new row
        String insertSql = "INSERT INTO reminders (habitId, reminderTime, isEnabled) VALUES (?, ?, 1)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
            pstmt.setInt(1, habitId);
            pstmt.setString(2, time);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error setting reminder: " + e.getMessage());
            return false;
        }
    }

    public boolean disableReminder(int reminderId) {
        String sql = "UPDATE reminders SET isEnabled = 0 WHERE reminderId = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, reminderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error disabling reminder: " + e.getMessage());
            return false;
        }
    }

    public List<Reminder> getRemindersForHabit(int habitId) {
        List<Reminder> list = new ArrayList<>();
        String sql = "SELECT reminderId, habitId, reminderTime, isEnabled FROM reminders WHERE habitId = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Reminder(
                            rs.getInt("reminderId"),
                            rs.getInt("habitId"),
                            rs.getString("reminderTime"),
                            rs.getInt("isEnabled") == 1
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching reminders: " + e.getMessage());
        }
        return list;
    }

    // ── PROGRESS REPORT ──────────────────────────────────────────────
    public ProgressReport generateReport() {
        int total   = getTotalCount();
        int done    = getDoneCount();
        float rate  = total > 0 ? (done * 100.0f / total) : 0f;
        return new ProgressReport(LocalDate.now().toString(), rate);
    }

    public int getTotalCount() { return getCountByStatus(null); }
    public int getDoneCount()  { return getCountByStatus("DONE"); }
    public int getPendingCount(){ return getCountByStatus("PENDING"); }

    private int getCountByStatus(String status) {
        String sql = (status == null)
                ? "SELECT COUNT(*) FROM habits"
                : "SELECT COUNT(*) FROM habits WHERE status = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return 0;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (status != null) pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting habits: " + e.getMessage());
        }
        return 0;
    }
}
