package view;

import controller.HabitController;
import model.Habit;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UpdateDeleteHabitUI extends JDialog {

    private final HabitController   habitController;
    private       List<Habit>       habits;
    private       JList<String>     habitList;
    private       DefaultListModel<String> listModel;

    private final JTextField        nameField;
    private final JTextField        categoryField;
    private final JComboBox<String> frequencyCombo;
    private final JButton           updateButton;
    private final JButton           deleteButton;
    private final JButton           closeButton;

    public UpdateDeleteHabitUI(JFrame parent, HabitController controller) {
        super(parent, "Update / Delete Habit", true);
        this.habitController = controller;

        setSize(560, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("Update or Delete a Habit", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        mainPanel.add(title, BorderLayout.NORTH);

        // Left: habit list
        listModel = new DefaultListModel<>();
        habitList = new JList<>(listModel);
        habitList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(habitList);
        scroll.setPreferredSize(new Dimension(220, 240));
        scroll.setBorder(BorderFactory.createTitledBorder("Select Habit"));
        mainPanel.add(scroll, BorderLayout.WEST);

        // Right: edit form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Edit Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Habit Name:"), gbc);
        nameField = new JTextField(13);
        gbc.gridx = 1; formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Category:"), gbc);
        categoryField = new JTextField(13);
        gbc.gridx = 1; formPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Frequency:"), gbc);
        frequencyCombo = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly", "Custom"});
        gbc.gridx = 1; formPanel.add(frequencyCombo, gbc);

        updateButton = new JButton("Update Habit");
        updateButton.setBackground(new Color(59, 130, 246));
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(updateButton, gbc);

        deleteButton = new JButton("Delete Habit");
        deleteButton.setBackground(new Color(239, 68, 68));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        gbc.gridy = 4;
        formPanel.add(deleteButton, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Bottom close
        closeButton = new JButton("Close");
        closeButton.setFocusPainted(false);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(closeButton);
        mainPanel.add(bottom, BorderLayout.SOUTH);

        add(mainPanel);
        loadHabits();

        // Selection listener — populate form
        habitList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        updateButton.addActionListener(e -> handleUpdate());
        deleteButton.addActionListener(e -> handleDelete());
        closeButton.addActionListener(e -> dispose());
    }

    private void loadHabits() {
        habits = habitController.getAllHabits();
        listModel.clear();
        for (Habit h : habits) {
            listModel.addElement(h.getName() + " [" + h.getCategory() + "]");
        }
        if (!habits.isEmpty()) habitList.setSelectedIndex(0);
    }

    private void populateForm() {
        int idx = habitList.getSelectedIndex();
        if (idx < 0 || idx >= habits.size()) return;
        Habit h = habits.get(idx);
        nameField.setText(h.getName());
        categoryField.setText(h.getCategory());
        // Match frequency combo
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
            JOptionPane.showMessageDialog(this, "Please select a habit to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Habit selected = habits.get(idx);
        String name     = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String freq     = (String) frequencyCombo.getSelectedItem();

        if (name.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Category cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (habitController.updateHabit(selected.getHabitId(), name, category, freq)) {
            JOptionPane.showMessageDialog(this, "✅  Habit updated successfully!", "Updated", JOptionPane.INFORMATION_MESSAGE);
            loadHabits();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update habit.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        int idx = habitList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select a habit to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Habit selected = habits.get(idx);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete \"" + selected.getName() + "\"?\nThis will also remove all logs and streaks.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (habitController.deleteHabit(selected.getHabitId())) {
                JOptionPane.showMessageDialog(this, "Habit deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                loadHabits();
                nameField.setText("");
                categoryField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete habit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
