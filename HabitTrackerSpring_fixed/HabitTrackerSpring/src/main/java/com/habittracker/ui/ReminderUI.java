package com.habittracker.ui;

import com.habittracker.controller.HabitController;
import com.habittracker.model.Habit;
import com.habittracker.model.Reminder;
import com.habittracker.notification.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.util.List;

@Component
@Lazy
public class ReminderUI extends JDialog {

    @Autowired private HabitController   habitController;
    @Autowired private NotificationService notificationService;

    private List<Habit>            habits;
    private List<Reminder>         currentReminders;
    private JComboBox<String>      habitCombo;
    private JTextField             timeField;
    private DefaultListModel<String> reminderListModel;
    private JList<String>          reminderList;

    public ReminderUI() {
        super((Frame) null, "Set / Disable Reminders", true);
        buildUI();
    }

    private void buildUI() {
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Reminder Management", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        main.add(title, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Set New Reminder"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Habit:"), gbc);
        habitCombo = new JComboBox<>();
        habitCombo.setPreferredSize(new Dimension(200, 26));
        gbc.gridx = 1; form.add(habitCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Time (HH:MM):"), gbc);
        timeField = new JTextField("08:00", 10);
        gbc.gridx = 1; form.add(timeField, gbc);

        JPanel timeBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton setBtn  = new JButton("Set Reminder");
        JButton testBtn = new JButton("Test Notification Now");
        setBtn.setBackground(new Color(20, 184, 166));
        setBtn.setForeground(Color.WHITE);
        setBtn.setFocusPainted(false);
        testBtn.setBackground(new Color(245, 158, 11));
        testBtn.setForeground(Color.WHITE);
        testBtn.setFocusPainted(false);
        timeBtnPanel.add(setBtn);
        timeBtnPanel.add(testBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(timeBtnPanel, gbc);

        // Reminder list
        reminderListModel = new DefaultListModel<>();
        reminderList      = new JList<>(reminderListModel);
        reminderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(reminderList);
        scroll.setBorder(BorderFactory.createTitledBorder("Existing Reminders"));
        scroll.setPreferredSize(new Dimension(440, 120));

        JButton disableBtn = new JButton("Disable Selected");
        disableBtn.setBackground(new Color(239, 68, 68));
        disableBtn.setForeground(Color.WHITE);
        disableBtn.setFocusPainted(false);

        JButton closeBtn = new JButton("Close");
        closeBtn.setFocusPainted(false);

        JPanel bottomBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottomBtns.add(disableBtn);
        bottomBtns.add(closeBtn);

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(form, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.add(bottomBtns, BorderLayout.SOUTH);

        main.add(center, BorderLayout.CENTER);
        add(main);

        habitCombo.addActionListener(e -> loadRemindersForSelected());
        setBtn.addActionListener(e -> handleSetReminder());
        testBtn.addActionListener(e -> handleTestNotification());
        disableBtn.addActionListener(e -> handleDisable());
        closeBtn.addActionListener(e -> setVisible(false));
    }

    public void loadData() {
        habits = habitController.getAllHabits();
        habitCombo.removeAllItems();
        for (Habit h : habits) {
            habitCombo.addItem(h.getHabitName() + " [" + h.getCategory() + "]");
        }
        if (!habits.isEmpty()) loadRemindersForSelected();
    }

    private void loadRemindersForSelected() {
        int idx = habitCombo.getSelectedIndex();
        if (idx < 0 || habits == null || idx >= habits.size()) return;
        currentReminders = habitController.getRemindersForHabit(habits.get(idx).getHabitId());
        reminderListModel.clear();
        if (currentReminders.isEmpty()) {
            reminderListModel.addElement("No reminders set for this habit.");
        } else {
            for (Reminder r : currentReminders) {
                reminderListModel.addElement(
                        "ID:" + r.getReminderId()
                        + "  Time: " + r.getReminderTime()
                        + "  [" + (r.isEnabled() ? "Enabled" : "Disabled") + "]"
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
            JOptionPane.showMessageDialog(this, "Enter time in HH:MM format (e.g. 08:30).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Habit selected = habits.get(idx);
        if (habitController.setReminder(selected.getHabitId(), selected.getHabitName(), time)) {
            JOptionPane.showMessageDialog(this,
                    "Reminder set for \"" + selected.getHabitName() + "\" at " + time + "\n"
                    + "You will receive a notification at that time every day.",
                    "Reminder Set", JOptionPane.INFORMATION_MESSAGE);
            loadRemindersForSelected();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to set reminder.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleTestNotification() {
        int idx = habitCombo.getSelectedIndex();
        if (idx < 0 || habits == null || idx >= habits.size()) {
            JOptionPane.showMessageDialog(this, "Please select a habit first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Habit selected = habits.get(idx);
        // Fire test notification immediately
        notificationService.triggerNotification(selected.getHabitName(), timeField.getText().trim());
    }

    private void handleDisable() {
        int idx = reminderList.getSelectedIndex();
        if (idx < 0 || currentReminders == null || currentReminders.isEmpty()
                || idx >= currentReminders.size()) {
            JOptionPane.showMessageDialog(this, "Please select a reminder.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Reminder r = currentReminders.get(idx);
        if (!r.isEnabled()) {
            JOptionPane.showMessageDialog(this, "Already disabled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (habitController.disableReminder(r.getReminderId())) {
            JOptionPane.showMessageDialog(this, "Reminder disabled.", "Done", JOptionPane.INFORMATION_MESSAGE);
            loadRemindersForSelected();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to disable.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
