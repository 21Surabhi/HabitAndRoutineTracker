package view;

import controller.HabitController;
import model.Habit;
import model.HabitLog;
import model.Streak;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewHistoryUI extends JDialog {

    private final HabitController   habitController;
    private final JComboBox<String> habitCombo;
    private final JTable            historyTable;
    private final DefaultTableModel tableModel;
    private final JLabel            streakLabel;
    private       List<Habit>       habits;

    public ViewHistoryUI(JFrame parent, HabitController controller) {
        super(parent, "View Habit History", true);
        this.habitController = controller;

        setSize(560, 420);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("Habit History & Streaks", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        mainPanel.add(title, BorderLayout.NORTH);

        // Top: habit selector + streak display
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Select Habit:"));
        habitCombo = new JComboBox<>();
        habitCombo.setPreferredSize(new Dimension(200, 26));
        topPanel.add(habitCombo);

        streakLabel = new JLabel("  Current Streak: 0  |  Longest: 0");
        streakLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        streakLabel.setForeground(new Color(234, 88, 12));
        topPanel.add(streakLabel);

        mainPanel.add(topPanel, BorderLayout.CENTER);

        // Table
        String[] cols = {"Log ID", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(24);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setPreferredSize(new Dimension(520, 240));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Close button
        JButton closeBtn = new JButton("Close");
        closeBtn.setFocusPainted(false);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(closeBtn);
        mainPanel.add(bottom, BorderLayout.SOUTH);

        add(mainPanel);

        // Load habits into combo
        loadHabits();

        habitCombo.addActionListener(e -> loadHistoryForSelected());
        closeBtn.addActionListener(e -> dispose());

        if (habitCombo.getItemCount() > 0) loadHistoryForSelected();
    }

    private void loadHabits() {
        habits = habitController.getAllHabits();
        habitCombo.removeAllItems();
        for (Habit h : habits) {
            habitCombo.addItem(h.getName() + " [" + h.getCategory() + "]");
        }
    }

    private void loadHistoryForSelected() {
        int idx = habitCombo.getSelectedIndex();
        if (idx < 0 || idx >= habits.size()) return;
        Habit selected = habits.get(idx);

        // Update table
        tableModel.setRowCount(0);
        List<HabitLog> logs = habitController.getHabitHistory(selected.getHabitId());
        if (logs.isEmpty()) {
            tableModel.addRow(new Object[]{"—", "No logs yet", "—"});
        } else {
            for (HabitLog log : logs) {
                tableModel.addRow(new Object[]{
                        log.getLogId(),
                        log.getLogDate().toString(),
                        log.getStatus() ? "Completed" : "Missed"
                });
            }
        }

        // Update streak
        Streak streak = habitController.getStreak(selected.getHabitId());
        if (streak != null) {
            streakLabel.setText("  Current Streak: " + streak.getCurrentStreak()
                    + "  |  Longest: " + streak.getLongestStreak());
        } else {
            streakLabel.setText("  Current Streak: 0  |  Longest: 0");
        }
    }
}
