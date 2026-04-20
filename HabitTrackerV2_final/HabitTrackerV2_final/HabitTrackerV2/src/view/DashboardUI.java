package view;

import controller.HabitController;
import model.Habit;
import model.ProgressReport;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardUI extends JFrame {

    private final HabitController habitController;
    private final User            currentUser;

    public DashboardUI(User user) {
        this.currentUser    = user;
        this.habitController = new HabitController();

        setTitle("Habit Tracker — Dashboard");
        setSize(460, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title
        JLabel titleLabel = new JLabel("Welcome, " + user.getName() + "!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Buttons — 3 columns, 2 rows
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JButton createHabitBtn  = new JButton("Create Habit");
        JButton logHabitBtn     = new JButton("Log Habit (Mark as Done)");
        JButton viewReportBtn   = new JButton("View Report");
        JButton viewHistoryBtn  = new JButton("View History & Streaks");
        JButton updateDeleteBtn = new JButton("Update / Delete Habit");
        JButton reminderBtn     = new JButton("Set Reminder");

        styleButton(createHabitBtn,  new Color(34, 197, 94));
        styleButton(logHabitBtn,     new Color(59, 130, 246));
        styleButton(viewReportBtn,   new Color(168, 85, 247));
        styleButton(viewHistoryBtn,  new Color(245, 158, 11));
        styleButton(updateDeleteBtn, new Color(239, 68, 68));
        styleButton(reminderBtn,     new Color(20, 184, 166));

        buttonPanel.add(createHabitBtn);
        buttonPanel.add(logHabitBtn);
        buttonPanel.add(viewReportBtn);
        buttonPanel.add(viewHistoryBtn);
        buttonPanel.add(updateDeleteBtn);
        buttonPanel.add(reminderBtn);

        panel.add(buttonPanel, BorderLayout.CENTER);

        // Logout
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.GRAY);
        logoutBtn.setFocusPainted(false);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutBtn);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);

        // ── Listeners ────────────────────────────────────────────────
        createHabitBtn.addActionListener(e -> {
            new CreateHabitUI(this).setVisible(true);
        });

        logHabitBtn.addActionListener(e -> handleLogHabit());

        viewReportBtn.addActionListener(e -> handleViewReport());

        viewHistoryBtn.addActionListener(e -> {
            new ViewHistoryUI(this, habitController).setVisible(true);
        });

        updateDeleteBtn.addActionListener(e -> {
            new UpdateDeleteHabitUI(this, habitController).setVisible(true);
        });

        reminderBtn.addActionListener(e -> {
            new ReminderUI(this, habitController).setVisible(true);
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
        });
    }

    // ── Log Habit ────────────────────────────────────────────────────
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
            items[i] = (i + 1) + ". " + h.getName()
                    + "  [" + h.getCategory() + " | " + h.getFrequency() + "]"
                    + "  — " + h.getStatus();
        }

        JList<String> list = new JList<>(items);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectedIndex(0);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(400, 180));

        int result = JOptionPane.showConfirmDialog(this, scroll,
                "Select Habit to Mark as DONE",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int idx = list.getSelectedIndex();
            if (idx < 0) return;
            Habit selected = habits.get(idx);

            if ("DONE".equals(selected.getStatus())) {
                JOptionPane.showMessageDialog(this,
                        "\"" + selected.getName() + "\" is already DONE today.",
                        "Already Done", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if (habitController.markAsDone(selected.getHabitId())) {
                JOptionPane.showMessageDialog(this,
                        "\"" + selected.getName() + "\" marked as DONE! Streak updated!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update habit.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── View Report ──────────────────────────────────────────────────
    private void handleViewReport() {
        ProgressReport report = habitController.generateReport();
        int total   = habitController.getTotalCount();
        int done    = habitController.getDoneCount();
        int pending = habitController.getPendingCount();

        String text = "──────────────────────────────\n"
                + "         HABIT REPORT\n"
                + "──────────────────────────────\n"
                + "  Total Habits     : " + total   + "\n"
                + "  Completed        : " + done    + "\n"
                + "  Pending          : " + pending + "\n"
                + "  Completion Rate  : " + String.format("%.1f%%", report.getCompletionRate()) + "\n"
                + "  Period           : " + report.getPeriod() + "\n"
                + "──────────────────────────────";

        JOptionPane.showMessageDialog(this, text, "Habit Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
    }
}
