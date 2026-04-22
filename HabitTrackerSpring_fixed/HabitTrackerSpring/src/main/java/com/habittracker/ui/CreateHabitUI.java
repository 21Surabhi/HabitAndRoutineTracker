package com.habittracker.ui;

import com.habittracker.controller.HabitController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@Lazy
public class CreateHabitUI extends JDialog {

    @Autowired private HabitController habitController;

    private JTextField        nameField;
    private JTextField        categoryField;
    private JComboBox<String> frequencyCombo;

    public CreateHabitUI() {
        super((Frame) null, "Create New Habit", true);
        buildUI();
    }

    private void buildUI() {
        setSize(420, 270);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 6, 7, 6);

        JLabel title = new JLabel("Create a New Habit", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Habit Name:"), gbc);
        nameField = new JTextField(15);
        gbc.gridx = 1; panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Category:"), gbc);
        categoryField = new JTextField(15);
        gbc.gridx = 1; panel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Frequency:"), gbc);
        frequencyCombo = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly", "Custom"});
        gbc.gridx = 1; panel.add(frequencyCombo, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton saveBtn   = new JButton("Save Habit");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.setBackground(new Color(34, 197, 94));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        cancelBtn.setBackground(new Color(239, 68, 68));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);

        saveBtn.addActionListener(e -> handleSave());
        cancelBtn.addActionListener(e -> {
            clearFields();
            setVisible(false);
        });
    }

    private void handleSave() {
        String name      = nameField.getText().trim();
        String category  = categoryField.getText().trim();
        String frequency = (String) frequencyCombo.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Habit name cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (habitController.createHabit(name, category, frequency)) {
            JOptionPane.showMessageDialog(this,
                    "Habit \"" + name + "\" created successfully!",
                    "Habit Created", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to save habit. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        categoryField.setText("");
        frequencyCombo.setSelectedIndex(0);
        nameField.requestFocus();
    }
}
