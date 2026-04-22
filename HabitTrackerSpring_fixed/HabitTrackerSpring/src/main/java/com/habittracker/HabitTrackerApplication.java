package com.habittracker;

import com.habittracker.ui.LoginUI;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.swing.*;

@SpringBootApplication
@EnableScheduling
public class HabitTrackerApplication {

    public static void main(String[] args) {
        // MUST be set before Spring starts — required for Swing on some systems
        System.setProperty("java.awt.headless", "false");

        // Start Spring Boot context (no web server — desktop app)
        ConfigurableApplicationContext context =
                SpringApplication.run(HabitTrackerApplication.class, args);

        // Launch Swing UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginUI loginUI = context.getBean(LoginUI.class);
            loginUI.setVisible(true);
        });
    }
}
