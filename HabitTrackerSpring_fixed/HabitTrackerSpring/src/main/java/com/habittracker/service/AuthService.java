package com.habittracker.service;

import com.habittracker.model.User;
import com.habittracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Registers a new user. Returns true on success.
     */
    public boolean register(String name, String email, String password) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) return false;

        if (userRepository.existsByEmail(email.trim().toLowerCase())) return false;

        User user = new User(name.trim(), email.trim().toLowerCase(), password.trim());
        userRepository.save(user);
        return true;
    }

    /**
     * Validates login. Supports hardcoded admin/admin as fallback.
     * Returns User on success, null on failure.
     */
    public User login(String emailOrUsername, String password) {
        if (emailOrUsername == null || password == null) return null;

        // Hardcoded admin fallback
        if ("admin".equalsIgnoreCase(emailOrUsername.trim())
                && "admin".equals(password.trim())) {
            // Return or create admin user
            Optional<User> admin = userRepository.findByEmail("admin@habit.com");
            if (admin.isPresent()) return admin.get();
            User adminUser = new User("Admin", "admin@habit.com", "admin");
            return userRepository.save(adminUser);
        }

        return userRepository
                .findByEmailAndPassword(emailOrUsername.trim().toLowerCase(), password.trim())
                .orElse(null);
    }

    /**
     * Checks if email already exists.
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }
}
