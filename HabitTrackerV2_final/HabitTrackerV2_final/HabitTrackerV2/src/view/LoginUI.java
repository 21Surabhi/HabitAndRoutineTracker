package view;

import controller.AuthController;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {

    private final JTextField     usernameField;
    private final JPasswordField passwordField;
    private final JButton        loginButton;
    private final JButton        registerButton;
    private final AuthController authController;

    public LoginUI() {
        authController = new AuthController();

        setTitle("Habit Tracker — Login");
        setSize(400, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Title
        JLabel titleLabel = new JLabel("Habit Tracker", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        JLabel subLabel = new JLabel("Build better habits every day", SwingConstants.CENTER);
        subLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        subLabel.setForeground(Color.GRAY);
        gbc.gridy = 1;
        panel.add(subLabel, gbc);

        // Username / Email
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Username / Email:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1; panel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        // Login button
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(59, 130, 246));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        // Register button
        registerButton = new JButton("New User? Register Here");
        registerButton.setBackground(new Color(243, 244, 246));
        registerButton.setForeground(new Color(59, 130, 246));
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setFont(new Font("SansSerif", Font.PLAIN, 11));
        gbc.gridy = 5;
        panel.add(registerButton, gbc);

        // Hint
        JLabel hint = new JLabel("(default: admin / admin)", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        hint.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 6;
        panel.add(hint, gbc);

        add(panel);

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> {
            RegisterUI reg = new RegisterUI(this);
            reg.setVisible(true);
        });
        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user = authController.login(username, password);
        if (user != null) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                DashboardUI dashboard = new DashboardUI(user);
                dashboard.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username/email or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            usernameField.requestFocus();
        }
    }
}
