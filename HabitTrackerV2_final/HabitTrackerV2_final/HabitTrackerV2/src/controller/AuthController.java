package controller;

import database.DBConnection;
import model.User;

import java.sql.*;

public class AuthController {

    /**
     * Registers a new user. Returns true on success, false if email already exists.
     */
    public boolean register(String name, String email, String password) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, email.trim().toLowerCase());
            pstmt.setString(3, password.trim());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            // SQLITE_CONSTRAINT means duplicate email
            System.err.println("Register error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Validates login credentials. Also accepts hardcoded admin/admin.
     * Returns the User object on success, null on failure.
     */
    public User login(String emailOrUsername, String password) {
        if (emailOrUsername == null || password == null) return null;

        // Hardcoded fallback: admin / admin
        if ("admin".equals(emailOrUsername.trim()) && "admin".equals(password.trim())) {
            return new User(1, "Admin", "admin@habit.com", "admin");
        }

        String sql = "SELECT userId, name, email, password FROM users WHERE email = ? AND password = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emailOrUsername.trim().toLowerCase());
            pstmt.setString(2, password.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("userId"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Checks if an email is already registered.
     */
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Email check error: " + e.getMessage());
        }
        return false;
    }
}
