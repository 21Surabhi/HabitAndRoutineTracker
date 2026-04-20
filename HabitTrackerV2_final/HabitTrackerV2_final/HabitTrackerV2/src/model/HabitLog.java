package model;

import java.time.LocalDate;

public class HabitLog {
    private int       logId;
    private int       habitId;
    private LocalDate logDate;
    private boolean   status;  // true = completed, false = missed

    public HabitLog(int habitId, LocalDate logDate, boolean status) {
        this.habitId = habitId;
        this.logDate = logDate;
        this.status  = status;
    }

    public HabitLog(int logId, int habitId, LocalDate logDate, boolean status) {
        this.logId   = logId;
        this.habitId = habitId;
        this.logDate = logDate;
        this.status  = status;
    }

    public int       getLogId()   { return logId; }
    public int       getHabitId() { return habitId; }
    public LocalDate getLogDate() { return logDate; }
    public boolean   getStatus()  { return status; }

    public void setLogId(int logId)         { this.logId = logId; }
    public void setHabitId(int habitId)     { this.habitId = habitId; }
    public void setLogDate(LocalDate date)  { this.logDate = date; }
    public void setStatus(boolean status)   { this.status = status; }

    public void addLog()    { /* handled by HabitController */ }
    public void updateLog() { /* handled by HabitController */ }
}
