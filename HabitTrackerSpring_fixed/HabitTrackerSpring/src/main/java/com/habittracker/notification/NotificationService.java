package com.habittracker.notification;

import com.habittracker.model.Reminder;
import com.habittracker.service.HabitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private HabitService habitService;

    private TrayIcon trayIcon = null;
    private boolean  traySupported = false;

    /**
     * Initialize system tray on startup.
     * Called once when Spring context starts.
     */
    public void initSystemTray() {
        if (!SystemTray.isSupported()) {
            System.out.println("System tray not supported on this platform.");
            return;
        }
        try {
            SystemTray tray = SystemTray.getSystemTray();

            // Create a simple colored image as tray icon
            Image image = createTrayImage();
            trayIcon = new TrayIcon(image, "Habit Tracker");
            trayIcon.setImageAutoSize(true);
            trayIcon.setToolTip("Habit Tracker - Reminders Active");
            tray.add(trayIcon);
            traySupported = true;
            System.out.println("System tray initialized successfully.");
        } catch (AWTException e) {
            System.err.println("Could not initialize system tray: " + e.getMessage());
        }
    }

    /**
     * Scheduled task — runs every minute to check reminders.
     * Compares current HH:MM with all enabled reminder times.
     */
    @Scheduled(fixedRate = 60000) // every 60 seconds
    public void checkReminders() {
        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));

        List<Reminder> reminders = habitService.getAllEnabledReminders();
        for (Reminder reminder : reminders) {
            if (reminder.getReminderTime().equals(currentTime)) {
                triggerNotification(reminder.getHabitName(), reminder.getReminderTime());
            }
        }
    }

    /**
     * Fires both system tray notification AND Swing popup.
     */
    public void triggerNotification(String habitName, String time) {
        String title   = "Habit Reminder";
        String message = "Time to complete: \"" + habitName + "\"  [" + time + "]";

        // 1. System tray notification
        if (traySupported && trayIcon != null) {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        }

        // 2. Swing popup — show on EDT
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog();
            dialog.setAlwaysOnTop(true);
            dialog.setTitle(title);
            dialog.setSize(380, 160);
            dialog.setLocationRelativeTo(null);
            dialog.setLayout(new BorderLayout(10, 10));

            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
            panel.setBackground(new Color(254, 243, 199));

            JLabel iconLabel = new JLabel("REMINDER", SwingConstants.CENTER);
            iconLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
            iconLabel.setForeground(new Color(146, 64, 14));

            JLabel msgLabel = new JLabel(
                "<html><center><b>" + habitName + "</b><br/>It's time to complete your habit!</center></html>",
                SwingConstants.CENTER
            );
            msgLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

            JButton okBtn = new JButton("OK - Got it!");
            okBtn.setBackground(new Color(34, 197, 94));
            okBtn.setForeground(Color.WHITE);
            okBtn.setFocusPainted(false);
            okBtn.addActionListener(e -> dialog.dispose());

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            btnPanel.setBackground(new Color(254, 243, 199));
            btnPanel.add(okBtn);

            panel.add(iconLabel, BorderLayout.NORTH);
            panel.add(msgLabel, BorderLayout.CENTER);
            panel.add(btnPanel, BorderLayout.SOUTH);

            dialog.add(panel);
            dialog.setVisible(true);

            // Auto-close after 10 seconds
            Timer autoClose = new Timer(10000, e -> dialog.dispose());
            autoClose.setRepeats(false);
            autoClose.start();
        });
    }

    /**
     * Creates a simple colored image for the system tray icon.
     */
    private Image createTrayImage() {
        int size = 16;
        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(size, size,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(34, 197, 94));
        g.fillOval(0, 0, size, size);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        g.drawString("H", 4, 12);
        g.dispose();
        return img;
    }
}
