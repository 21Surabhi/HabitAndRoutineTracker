package com.habittracker.ui;

import com.habittracker.controller.AuthController;
import com.habittracker.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@Lazy
public class LoginUI extends JFrame {

    @Autowired private AuthController      authController;
    @Autowired private ApplicationContext  context;

    private JTextField     usernameField;
    private JPasswordField passwordField;

    public LoginUI() {
        buildUI();
    }

    private void buildUI() {
        setTitle("Habit Tracker - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Title
        JLabel title = new JLabel("Habit Tracker", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        JLabel sub = new JLabel("Build better habits every day", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.ITALIC, 11));
        sub.setForeground(Color.GRAY);
        gbc.gridy = 1;
        panel.add(sub, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Username / Email:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        // Login button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(59, 130, 246));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        // Register button
        JButton registerBtn = new JButton("New User? Register Here");
        registerBtn.setBackground(new Color(243, 244, 246));
        registerBtn.setForeground(new Color(59, 130, 246));
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gbc.gridy = 5;
        panel.add(registerBtn, gbc);

        JLabel hint = new JLabel("(default: admin / admin)", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        hint.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 6;
        panel.add(hint, gbc);

        add(panel);

        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> {
            RegisterUI reg = context.getBean(RegisterUI.class);
            reg.setVisible(true);
        });
        getRootPane().setDefaultButton(loginBtn);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user = authController.login(username, password);
        if (user != null) {
            setVisible(false);
            SwingUtilities.invokeLater(() -> {
                DashboardUI dashboard = context.getBean(DashboardUI.class);
                dashboard.setCurrentUser(user);
                dashboard.refresh();
                dashboard.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username/email or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            usernameField.requestFocus();
        }
    }
}
