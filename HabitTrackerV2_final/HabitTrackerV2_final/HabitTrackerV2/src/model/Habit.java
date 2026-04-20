package model;

public class Habit {
    private int    habitId;
    private String habitName;
    private String category;
    private String frequency;
    private String status;   // "DONE" or "PENDING"

    public Habit(String habitName, String category, String frequency) {
        this.habitName = habitName;
        this.category  = category;
        this.frequency = frequency;
        this.status    = "PENDING";
    }

    public Habit(int habitId, String habitName, String category, String frequency, String status) {
        this.habitId   = habitId;
        this.habitName = habitName;
        this.category  = category;
        this.frequency = frequency;
        this.status    = status;
    }

    // Getters
    public int    getId()        { return habitId; }
    public int    getHabitId()   { return habitId; }
    public String getName()      { return habitName; }
    public String getHabitName() { return habitName; }
    public String getCategory()  { return category; }
    public String getFrequency() { return frequency; }
    public String getStatus()    { return status; }

    // Setters
    public void setHabitId(int habitId)         { this.habitId = habitId; }
    public void setHabitName(String habitName)   { this.habitName = habitName; }
    public void setCategory(String category)     { this.category = category; }
    public void setFrequency(String frequency)   { this.frequency = frequency; }
    public void setStatus(String status)         { this.status = status; }

    public void createHabit() { /* handled by HabitController */ }
    public void updateHabit() { /* handled by HabitController */ }
    public void deleteHabit() { /* handled by HabitController */ }

    @Override
    public String toString() {
        return "[" + status + "] " + habitName + " | " + category + " | " + frequency;
    }
}
