package com.habittracker;

import com.habittracker.notification.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AppStartupRunner implements ApplicationRunner {

    @Autowired
    private NotificationService notificationService;

    @Override
    public void run(ApplicationArguments args) {
        // Initialize system tray icon when app starts
        notificationService.initSystemTray();
        System.out.println("Habit Tracker started. Reminder scheduler is active.");
    }
}
