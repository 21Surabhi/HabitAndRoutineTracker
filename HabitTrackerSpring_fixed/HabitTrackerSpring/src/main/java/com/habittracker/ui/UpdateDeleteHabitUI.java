package com.habittracker.ui;

import com.habittracker.controller.HabitController;
import com.habittracker.model.Habit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.util.List;

@Component
@Lazy
public class UpdateDeleteHabitUI extends JDialog {

    @Autowired private HabitController habitController;

    private List<Habit>            habits;
    private DefaultListModel<String> listModel;
    private JList<String>          habitList;
    private JTextField             nameField;
    private JTextField             categoryField;
    private JComboBox<String>      frequencyCombo;

    public UpdateDeleteHabitUI() {
        super((Frame) null, "Update / Delete Habit", true);
        buildUI();
    }

    private void buildUI() {
        setSize(560, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Update or Delete a Habit", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        main.add(title, BorderLayout.NORTH);

        // Left: list
        listModel = new DefaultListModel<>();
        habitList = new JList<>(listModel);
        habitList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(habitList);
        scroll.setPreferredSize(new Dimension(220, 240));
        scroll.setBorder(BorderFactory.createTitledBorder("Select Habit"));
        main.add(scroll, BorderLayout.WEST);

        // Right: form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Edit Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Habit Name:"), gbc);
        nameField = new JTextField(13);
        gbc.gridx = 1; form.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Category:"), gbc);
        categoryField = new JTextField(13);
        gbc.gridx = 1; form.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Frequency:"), gbc);
        frequencyCombo = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly", "Custom"});
        gbc.gridx = 1; form.add(frequencyCombo, gbc);

        JButton updateBtn = new JButton("Update Habit");
        updateBtn.setBackground(new Color(59, 130, 246));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(updateBtn, gbc);

        JButton deleteBtn = new JButton("Delete Habit");
        deleteBtn.setBackground(new Color(239, 68, 68));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        gbc.gridy = 4;
        form.add(deleteBtn, gbc);

        main.add(form, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.setFocusPainted(false);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(closeBtn);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);

        habitList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });
        updateBtn.addActionListener(e -> handleUpdate());
        deleteBtn.addActionListener(e -> handleDelete());
        closeBtn.addActionListener(e -> setVisible(false));
    }

    public void loadHabits() {
        habits = habitController.getAllHabits();
        listModel.clear();
        for (Habit h : habits) {
            listModel.addElement(h.getHabitName() + " [" + h.getCategory() + "]");
        }
        if (!habits.isEmpty()) habitList.setSelectedIndex(0);
    }

    private void populateForm() {
        int idx = habitList.getSelectedIndex();
        if (idx < 0 || idx >= habits.size()) return;
        Habit h = habits.get(idx);
        nameField.setText(h.getHabitName());
        categoryField.setText(h.getCategory());
        for (int i = 0; i < frequencyCombo.getItemCount(); i++) {
            if (frequencyCombo.getItemAt(i).equalsIgnoreCase(h.getFrequency())) {
                frequencyCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void handleUpdate() {
        int idx = habitList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select a habit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name     = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String freq     = (String) frequencyCombo.getSelectedItem();

        if (name.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Category cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (habitController.updateHabit(habits.get(idx).getHabitId(), name, category, freq)) {
            JOptionPane.showMessageDialog(this, "Habit updated successfully!", "Updated", JOptionPane.INFORMATION_MESSAGE);
            loadHabits();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update habit.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        int idx = habitList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select a habit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Habit selected = habits.get(idx);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getHabitName() + "\"?\nThis removes all logs and streaks.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (habitController.deleteHabit(selected.getHabitId())) {
                JOptionPane.showMessageDialog(this, "Habit deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                loadHabits();
                nameField.setText("");
                categoryField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
