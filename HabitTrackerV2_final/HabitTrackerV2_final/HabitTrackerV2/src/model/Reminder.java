package model;

public class Reminder {
    private int     reminderId;
    private int     habitId;
    private String  reminderTime;  // stored as "HH:MM"
    private boolean isEnabled;

    public Reminder(int habitId, String reminderTime, boolean isEnabled) {
        this.habitId      = habitId;
        this.reminderTime = reminderTime;
        this.isEnabled    = isEnabled;
    }

    public Reminder(int reminderId, int habitId, String reminderTime, boolean isEnabled) {
        this.reminderId   = reminderId;
        this.habitId      = habitId;
        this.reminderTime = reminderTime;
        this.isEnabled    = isEnabled;
    }

    public int     getReminderId()   { return reminderId; }
    public int     getHabitId()      { return habitId; }
    public String  getReminderTime() { return reminderTime; }
    public boolean isEnabled()       { return isEnabled; }

    public void setReminderId(int id)           { this.reminderId = id; }
    public void setHabitId(int habitId)         { this.habitId = habitId; }
    public void setReminderTime(String time)    { this.reminderTime = time; }
    public void setEnabled(boolean enabled)     { this.isEnabled = enabled; }

    public void enableReminder()  { this.isEnabled = true; }
    public void disableReminder() { this.isEnabled = false; }
}
