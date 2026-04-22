package com.habittracker.service;

import com.habittracker.model.*;
import com.habittracker.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class HabitService {

    @Autowired private HabitRepository    habitRepository;
    @Autowired private HabitLogRepository habitLogRepository;
    @Autowired private StreakRepository   streakRepository;
    @Autowired private ReminderRepository reminderRepository;

    // ── CREATE ───────────────────────────────────────────────────────
    @Transactional
    public boolean createHabit(String name, String category, String frequency) {
        if (name == null || name.trim().isEmpty()
                || category == null || category.trim().isEmpty()
                || frequency == null || frequency.trim().isEmpty()) return false;

        Habit habit = new Habit(name.trim(), category.trim(), frequency.trim());
        habit = habitRepository.save(habit);

        // Initialize streak
        Streak streak = new Streak(habit.getHabitId());
        streakRepository.save(streak);
        return true;
    }

    // ── READ ─────────────────────────────────────────────────────────
    public List<Habit> getAllHabits() {
        return habitRepository.findAllByOrderByHabitIdAsc();
    }

    public Optional<Habit> getHabitById(int id) {
        return habitRepository.findById(id);
    }

    // ── UPDATE ───────────────────────────────────────────────────────
    @Transactional
    public boolean updateHabit(int habitId, String name, String category, String frequency) {
        Optional<Habit> opt = habitRepository.findById(habitId);
        if (opt.isEmpty()) return false;

        Habit habit = opt.get();
        habit.setHabitName(name.trim());
        habit.setCategory(category.trim());
        habit.setFrequency(frequency.trim());
        habitRepository.save(habit);
        return true;
    }

    // ── DELETE ───────────────────────────────────────────────────────
    @Transactional
    public boolean deleteHabit(int habitId) {
        if (!habitRepository.existsById(habitId)) return false;

        // Remove related data
        List<HabitLog> logs = habitLogRepository.findByHabitIdOrderByLogDateDesc(habitId);
        habitLogRepository.deleteAll(logs);

        streakRepository.findById(habitId).ifPresent(streakRepository::delete);

        List<Reminder> reminders = reminderRepository.findByHabitId(habitId);
        reminderRepository.deleteAll(reminders);

        habitRepository.deleteById(habitId);
        return true;
    }

    // ── LOG HABIT COMPLETION ─────────────────────────────────────────
    @Transactional
    public boolean logHabitCompletion(int habitId, boolean completed) {
        Optional<Habit> opt = habitRepository.findById(habitId);
        if (opt.isEmpty()) return false;

        LocalDate today = LocalDate.now();
        Habit habit = opt.get();

        // Check if already logged today
        Optional<HabitLog> existingLog =
                habitLogRepository.findByHabitIdAndLogDate(habitId, today);

        if (existingLog.isPresent()) {
            HabitLog log = existingLog.get();
            log.setStatus(completed);
            habitLogRepository.save(log);
        } else {
            HabitLog log = new HabitLog(habitId, today, completed);
            habitLogRepository.save(log);
        }

        // Update habit status
        habit.setStatus(completed ? "DONE" : "PENDING");
        habitRepository.save(habit);

        // Update streak
        Streak streak = streakRepository.findById(habitId)
                .orElse(new Streak(habitId));
        if (completed) {
            streak.increaseStreak();
        } else {
            streak.resetStreak();
        }
        streakRepository.save(streak);
        return true;
    }

    public boolean markAsDone(int habitId) {
        return logHabitCompletion(habitId, true);
    }

    // ── HISTORY ──────────────────────────────────────────────────────
    public List<HabitLog> getHabitHistory(int habitId) {
        return habitLogRepository.findByHabitIdOrderByLogDateDesc(habitId);
    }

    public List<HabitLog> getAllHistory() {
        return habitLogRepository.findAllByOrderByLogDateDesc();
    }

    // ── STREAK ───────────────────────────────────────────────────────
    public Streak getStreak(int habitId) {
        return streakRepository.findById(habitId).orElse(new Streak(habitId));
    }

    // ── REMINDERS ────────────────────────────────────────────────────
    @Transactional
    public boolean setReminder(int habitId, String habitName, String time) {
        Reminder reminder = new Reminder(habitId, habitName, time);
        reminderRepository.save(reminder);
        return true;
    }

    @Transactional
    public boolean disableReminder(int reminderId) {
        Optional<Reminder> opt = reminderRepository.findById(reminderId);
        if (opt.isEmpty()) return false;
        Reminder r = opt.get();
        r.disableReminder();
        reminderRepository.save(r);
        return true;
    }

    public List<Reminder> getRemindersForHabit(int habitId) {
        return reminderRepository.findByHabitId(habitId);
    }

    public List<Reminder> getAllEnabledReminders() {
        return reminderRepository.findByEnabledTrue();
    }

    // ── PROGRESS REPORT ──────────────────────────────────────────────
    public ProgressReport generateReport() {
        long total   = habitRepository.count();
        long done    = habitRepository.countByStatus("DONE");
        long pending = habitRepository.countByStatus("PENDING");
        return new ProgressReport(
                LocalDate.now().toString(),
                (int) total, (int) done, (int) pending
        );
    }
}
