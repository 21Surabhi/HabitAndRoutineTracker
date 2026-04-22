package com.habittracker.ui;

import com.habittracker.controller.HabitController;
import com.habittracker.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.util.List;

@Component
@Lazy
public class DashboardUI extends JFrame {

    @Autowired private HabitController   habitController;
    @Autowired private ApplicationContext context;

    private User   currentUser;
    private JLabel welcomeLabel;

    public DashboardUI() {
        buildUI();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void refresh() {
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getName() + "!");
        }
    }

    private void buildUI() {
        setTitle("Habit Tracker - Dashboard");
        setSize(480, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        welcomeLabel = new JLabel("Welcome!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        panel.add(welcomeLabel, BorderLayout.NORTH);

        // 3x2 button grid
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JButton createBtn   = makeButton("Create Habit",         new Color(34, 197, 94));
        JButton logBtn      = makeButton("Log Habit (Done)",     new Color(59, 130, 246));
        JButton reportBtn   = makeButton("View Report",          new Color(168, 85, 247));
        JButton historyBtn  = makeButton("View History",         new Color(245, 158, 11));
        JButton updateBtn   = makeButton("Update / Delete",      new Color(239, 68, 68));
        JButton reminderBtn = makeButton("Set Reminder",         new Color(20, 184, 166));

        buttonPanel.add(createBtn);
        buttonPanel.add(logBtn);
        buttonPanel.add(reportBtn);
        buttonPanel.add(historyBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(reminderBtn);
        panel.add(buttonPanel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFocusPainted(false);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(logoutBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        add(panel);

        createBtn.addActionListener(e -> {
            CreateHabitUI ui = context.getBean(CreateHabitUI.class);
            ui.setVisible(true);
        });

        logBtn.addActionListener(e -> handleLogHabit());

        reportBtn.addActionListener(e -> handleViewReport());

        historyBtn.addActionListener(e -> {
            ViewHistoryUI ui = context.getBean(ViewHistoryUI.class);
            ui.loadData();
            ui.setVisible(true);
        });

        updateBtn.addActionListener(e -> {
            UpdateDeleteHabitUI ui = context.getBean(UpdateDeleteHabitUI.class);
            ui.loadHabits();
            ui.setVisible(true);
        });

        reminderBtn.addActionListener(e -> {
            ReminderUI ui = context.getBean(ReminderUI.class);
            ui.loadData();
            ui.setVisible(true);
        });

        logoutBtn.addActionListener(e -> {
            currentUser = null;
            setVisible(false);
            SwingUtilities.invokeLater(() -> {
                LoginUI loginUI = context.getBean(LoginUI.class);
                loginUI.setVisible(true);
            });
        });
    }

    private void handleLogHabit() {
        List<Habit> habits = habitController.getAllHabits();
        if (habits.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No habits found. Please create a habit first.",
                    "No Habits", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] items = new String[habits.size()];
        for (int i = 0; i < habits.size(); i++) {
            Habit h = habits.get(i);
            items[i] = (i + 1) + ". " + h.getHabitName()
                    + "  [" + h.getCategory() + " | " + h.getFrequency() + "]"
                    + "  - " + h.getStatus();
        }

        JList<String> list = new JList<>(items);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectedIndex(0);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(400, 200));

        int result = JOptionPane.showConfirmDialog(this, scroll,
                "Select Habit to Mark as DONE",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int idx = list.getSelectedIndex();
            if (idx < 0) return;
            Habit selected = habits.get(idx);

            if ("DONE".equals(selected.getStatus())) {
                JOptionPane.showMessageDialog(this,
                        "\"" + selected.getHabitName() + "\" is already DONE today.",
                        "Already Done", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if (habitController.markAsDone(selected.getHabitId())) {
                Streak streak = habitController.getStreak(selected.getHabitId());
                JOptionPane.showMessageDialog(this,
                        "\"" + selected.getHabitName() + "\" marked as DONE!\n"
                        + "Current Streak: " + streak.getCurrentStreak() + " days",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update habit.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleViewReport() {
        ProgressReport report = habitController.generateReport();
        String text = "------------------------------\n"
                + "        HABIT REPORT\n"
                + "------------------------------\n"
                + "  Total Habits    : " + report.getTotalHabits()     + "\n"
                + "  Completed       : " + report.getCompletedHabits() + "\n"
                + "  Pending         : " + report.getPendingHabits()   + "\n"
                + "  Completion Rate : " + String.format("%.1f%%", report.getCompletionRate()) + "\n"
                + "  Period          : " + report.getPeriod()          + "\n"
                + "------------------------------";
        JOptionPane.showMessageDialog(this, text, "Habit Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        return btn;
    }
}
