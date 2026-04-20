package view;

import controller.HabitController;

import javax.swing.*;
import java.awt.*;

public class CreateHabitUI extends JDialog {

    private final JTextField         nameField;
    private final JTextField         categoryField;
    private final JComboBox<String>  frequencyCombo;
    private final JButton            saveButton;
    private final JButton            cancelButton;
    private final HabitController    habitController;

    public CreateHabitUI(JFrame parent) {
        super(parent, "Create New Habit", true);
        habitController = new HabitController();

        setSize(420, 270);
        setLocationRelativeTo(parent);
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
        saveButton   = new JButton("Save Habit");
        cancelButton = new JButton("Cancel");

        saveButton.setBackground(new Color(34, 197, 94));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        cancelButton.setBackground(new Color(239, 68, 68));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);

        btnPanel.add(saveButton);
        btnPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);

        saveButton.addActionListener(e -> handleSave());
        cancelButton.addActionListener(e -> dispose());
    }

    private void handleSave() {
        String name      = nameField.getText().trim();
        String category  = categoryField.getText().trim();
        String frequency = (String) frequencyCombo.getSelectedItem();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Habit name cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }
        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Category cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            categoryField.requestFocus();
            return;
        }

        if (habitController.createHabit(name, category, frequency)) {
            JOptionPane.showMessageDialog(this,
                    "✅  Habit \"" + name + "\" created successfully!",
                    "Habit Created", JOptionPane.INFORMATION_MESSAGE);
            nameField.setText("");
            categoryField.setText("");
            frequencyCombo.setSelectedIndex(0);
            nameField.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to save habit. Please try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
