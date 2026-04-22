package com.habittracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "habit_logs")
public class HabitLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int logId;

    @Column(nullable = false)
    private int habitId;

    @Column(nullable = false)
    private LocalDate logDate;

    @Column(nullable = false)
    private boolean status; // true = completed, false = missed

    public HabitLog() {}

    public HabitLog(int habitId, LocalDate logDate, boolean status) {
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
}
