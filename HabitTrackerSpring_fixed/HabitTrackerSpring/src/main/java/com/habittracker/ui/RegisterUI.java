package com.habittracker.ui;

import com.habittracker.controller.AuthController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@Lazy
public class RegisterUI extends JDialog {

    @Autowired private AuthController authController;

    private JTextField     nameField;
    private JTextField     emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    public RegisterUI() {
        super((Frame) null, "Register New Account", true);
        buildUI();
    }

    private void buildUI() {
        setSize(420, 310);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        JLabel title = new JLabel("Create Your Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(15);
        gbc.gridx = 1; panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(15);
        gbc.gridx = 1; panel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1; panel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Confirm Password:"), gbc);
        confirmField = new JPasswordField(15);
        gbc.gridx = 1; panel.add(confirmField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton registerBtn = new JButton("Register");
        JButton cancelBtn   = new JButton("Cancel");

        registerBtn.setBackground(new Color(34, 197, 94));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        cancelBtn.setBackground(new Color(107, 114, 128));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        btnPanel.add(registerBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);

        registerBtn.addActionListener(e -> handleRegister());
        cancelBtn.addActionListener(e -> {
            clearFields();
            setVisible(false);
        });
        getRootPane().setDefaultButton(registerBtn);
    }

    private void handleRegister() {
        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm  = new String(confirmField.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            confirmField.setText("");
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = authController.register(name, email, password);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Account created! You can now log in with your email and password.",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            setVisible(false);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration failed. This email may already be registered.",
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmField.setText("");
    }
}
