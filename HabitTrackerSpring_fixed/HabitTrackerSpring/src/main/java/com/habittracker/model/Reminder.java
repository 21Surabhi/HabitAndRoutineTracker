package com.habittracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int reminderId;

    @Column(nullable = false)
    private int habitId;

    @Column(nullable = false)
    private String habitName;

    @Column(nullable = false)
    private String reminderTime; // "HH:MM"

    @Column(nullable = false)
    private boolean enabled = true;

    public Reminder() {}

    public Reminder(int habitId, String habitName, String reminderTime) {
        this.habitId      = habitId;
        this.habitName    = habitName;
        this.reminderTime = reminderTime;
        this.enabled      = true;
    }

    public int     getReminderId()   { return reminderId; }
    public int     getHabitId()      { return habitId; }
    public String  getHabitName()    { return habitName; }
    public String  getReminderTime() { return reminderTime; }
    public boolean isEnabled()       { return enabled; }

    public void setReminderId(int id)           { this.reminderId = id; }
    public void setHabitId(int habitId)         { this.habitId = habitId; }
    public void setHabitName(String name)       { this.habitName = name; }
    public void setReminderTime(String time)    { this.reminderTime = time; }
    public void setEnabled(boolean enabled)     { this.enabled = enabled; }

    public void enableReminder()  { this.enabled = true; }
    public void disableReminder() { this.enabled = false; }
}
