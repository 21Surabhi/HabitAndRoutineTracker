package view;

import controller.HabitController;
import model.Habit;
import model.Reminder;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReminderUI extends JDialog {

    private final HabitController   habitController;
    private       List<Habit>       habits;
    private final JComboBox<String> habitCombo;
    private final JTextField        timeField;
    private final JList<String>     reminderList;
    private final DefaultListModel<String> reminderListModel;
    private       List<Reminder>    currentReminders;

    public ReminderUI(JFrame parent, HabitController controller) {
        super(parent, "Set / Disable Reminders", true);
        this.habitController = controller;

        setSize(500, 380);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Reminder Management", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        mainPanel.add(title, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Set New Reminder"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Habit:"), gbc);
        habitCombo = new JComboBox<>();
        habitCombo.setPreferredSize(new Dimension(200, 26));
        gbc.gridx = 1; formPanel.add(habitCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Time (HH:MM):"), gbc);
        timeField = new JTextField("08:00", 10);
        gbc.gridx = 1; formPanel.add(timeField, gbc);

        JButton setBtn = new JButton("Set Reminder");
        setBtn.setBackground(new Color(20, 184, 166));
        setBtn.setForeground(Color.WHITE);
        setBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(setBtn, gbc);

        // Reminder list
        reminderListModel = new DefaultListModel<>();
        reminderList      = new JList<>(reminderListModel);
        reminderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(reminderList);
        scroll.setBorder(BorderFactory.createTitledBorder("Existing Reminders for Selected Habit"));
        scroll.setPreferredSize(new Dimension(440, 120));

        JButton disableBtn = new JButton("Disable Selected Reminder");
        disableBtn.setBackground(new Color(239, 68, 68));
        disableBtn.setForeground(Color.WHITE);
        disableBtn.setFocusPainted(false);

        JButton closeBtn = new JButton("Close");
        closeBtn.setFocusPainted(false);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottomPanel.add(disableBtn);
        bottomPanel.add(closeBtn);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        loadHabits();

        habitCombo.addActionListener(e -> loadRemindersForSelected());
        setBtn.addActionListener(e -> handleSetReminder());
        disableBtn.addActionListener(e -> handleDisableReminder());
        closeBtn.addActionListener(e -> dispose());

        if (habitCombo.getItemCount() > 0) loadRemindersForSelected();
    }

    private void loadHabits() {
        habits = habitController.getAllHabits();
        habitCombo.removeAllItems();
        for (Habit h : habits) {
            habitCombo.addItem(h.getName() + " [" + h.getCategory() + "]");
        }
    }

    private void loadRemindersForSelected() {
        int idx = habitCombo.getSelectedIndex();
        if (idx < 0 || idx >= habits.size()) return;
        Habit selected = habits.get(idx);
        currentReminders = habitController.getRemindersForHabit(selected.getHabitId());
        reminderListModel.clear();
        if (currentReminders.isEmpty()) {
            reminderListModel.addElement("No reminders set for this habit.");
        } else {
            for (Reminder r : currentReminders) {
                reminderListModel.addElement(
                        "ID: " + r.getReminderId()
                        + "  |  Time: " + r.getReminderTime()
                        + "  |  " + (r.isEnabled() ? "Enabled" : "Disabled")
                );
            }
        }
    }

    private void handleSetReminder() {
        int idx = habitCombo.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select a habit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String time = timeField.getText().trim();
        if (!time.matches("\\d{2}:\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Please enter time in HH:MM format (e.g. 08:30).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Habit selected = habits.get(idx);
        if (habitController.setReminder(selected.getHabitId(), time)) {
            JOptionPane.showMessageDialog(this,
                    "Reminder set for \"" + selected.getName() + "\" at " + time,
                    "Reminder Set", JOptionPane.INFORMATION_MESSAGE);
            loadRemindersForSelected();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to set reminder.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDisableReminder() {
        int idx = reminderList.getSelectedIndex();
        if (idx < 0 || currentReminders == null || currentReminders.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a reminder to disable.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (idx >= currentReminders.size()) return;

        Reminder selected = currentReminders.get(idx);
        if (!selected.isEnabled()) {
            JOptionPane.showMessageDialog(this, "This reminder is already disabled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (habitController.disableReminder(selected.getReminderId())) {
            JOptionPane.showMessageDialog(this, "Reminder disabled successfully.", "Done", JOptionPane.INFORMATION_MESSAGE);
            loadRemindersForSelected();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to disable reminder.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
