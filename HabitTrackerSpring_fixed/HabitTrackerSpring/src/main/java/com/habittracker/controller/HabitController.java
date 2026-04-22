package com.habittracker.controller;

import com.habittracker.model.*;
import com.habittracker.service.HabitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Optional;

@Controller
public class HabitController {

    @Autowired
    private HabitService habitService;

    public boolean createHabit(String name, String category, String frequency) {
        return habitService.createHabit(name, category, frequency);
    }

    public List<Habit> getAllHabits() {
        return habitService.getAllHabits();
    }

    public Optional<Habit> getHabitById(int id) {
        return habitService.getHabitById(id);
    }

    public boolean updateHabit(int habitId, String name, String category, String frequency) {
        return habitService.updateHabit(habitId, name, category, frequency);
    }

    public boolean deleteHabit(int habitId) {
        return habitService.deleteHabit(habitId);
    }

    public boolean markAsDone(int habitId) {
        return habitService.markAsDone(habitId);
    }

    public boolean logHabitCompletion(int habitId, boolean completed) {
        return habitService.logHabitCompletion(habitId, completed);
    }

    public List<HabitLog> getHabitHistory(int habitId) {
        return habitService.getHabitHistory(habitId);
    }

    public List<HabitLog> getAllHistory() {
        return habitService.getAllHistory();
    }

    public Streak getStreak(int habitId) {
        return habitService.getStreak(habitId);
    }

    public boolean setReminder(int habitId, String habitName, String time) {
        return habitService.setReminder(habitId, habitName, time);
    }

    public boolean disableReminder(int reminderId) {
        return habitService.disableReminder(reminderId);
    }

    public List<Reminder> getRemindersForHabit(int habitId) {
        return habitService.getRemindersForHabit(habitId);
    }

    public List<Reminder> getAllEnabledReminders() {
        return habitService.getAllEnabledReminders();
    }

    public ProgressReport generateReport() {
        return habitService.generateReport();
    }
}
