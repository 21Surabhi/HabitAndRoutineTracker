package com.habittracker.ui;

import com.habittracker.controller.HabitController;
import com.habittracker.model.Habit;
import com.habittracker.model.HabitLog;
import com.habittracker.model.Streak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Component
@Lazy
public class ViewHistoryUI extends JDialog {

    @Autowired private HabitController habitController;

    private JComboBox<String>  habitCombo;
    private DefaultTableModel  tableModel;
    private JLabel             streakLabel;
    private List<Habit>        habits;

    public ViewHistoryUI() {
        super((Frame) null, "View Habit History", true);
        buildUI();
    }

    private void buildUI() {
        setSize(560, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Habit History and Streaks", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        main.add(title, BorderLayout.NORTH);

        // Top selector
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Select Habit:"));
        habitCombo = new JComboBox<>();
        habitCombo.setPreferredSize(new Dimension(200, 26));
        topPanel.add(habitCombo);

        streakLabel = new JLabel("  Current Streak: 0  |  Longest: 0");
        streakLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        streakLabel.setForeground(new Color(234, 88, 12));
        topPanel.add(streakLabel);

        // Table
        String[] cols = {"Log ID", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(table);

        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(topPanel, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.setFocusPainted(false);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(closeBtn);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);

        habitCombo.addActionListener(e -> loadHistoryForSelected());
        closeBtn.addActionListener(e -> setVisible(false));
    }

    public void loadData() {
        habits = habitController.getAllHabits();
        habitCombo.removeAllItems();
        for (Habit h : habits) {
            habitCombo.addItem(h.getHabitName() + " [" + h.getCategory() + "]");
        }
        if (!habits.isEmpty()) loadHistoryForSelected();
    }

    private void loadHistoryForSelected() {
        int idx = habitCombo.getSelectedIndex();
        if (idx < 0 || habits == null || idx >= habits.size()) return;
        Habit selected = habits.get(idx);

        tableModel.setRowCount(0);
        List<HabitLog> logs = habitController.getHabitHistory(selected.getHabitId());
        if (logs.isEmpty()) {
            tableModel.addRow(new Object[]{"--", "No logs yet", "--"});
        } else {
            for (HabitLog log : logs) {
                tableModel.addRow(new Object[]{
                        log.getLogId(),
                        log.getLogDate().toString(),
                        log.getStatus() ? "Completed" : "Missed"
                });
            }
        }

        Streak streak = habitController.getStreak(selected.getHabitId());
        if (streak != null) {
            streakLabel.setText("  Current Streak: " + streak.getCurrentStreak()
                    + " days  |  Longest: " + streak.getLongestStreak() + " days");
        } else {
            streakLabel.setText("  Current Streak: 0  |  Longest: 0");
        }
    }
}
