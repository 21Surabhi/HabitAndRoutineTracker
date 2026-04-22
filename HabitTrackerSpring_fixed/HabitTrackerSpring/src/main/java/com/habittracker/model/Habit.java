package com.habittracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "habits")
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int habitId;

    @Column(nullable = false)
    private String habitName;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String frequency;

    @Column(nullable = false)
    private String status = "PENDING";

    public Habit() {}

    public Habit(String habitName, String category, String frequency) {
        this.habitName = habitName;
        this.category  = category;
        this.frequency = frequency;
        this.status    = "PENDING";
    }

    public int    getHabitId()   { return habitId; }
    public String getHabitName() { return habitName; }
    public String getName()      { return habitName; }
    public String getCategory()  { return category; }
    public String getFrequency() { return frequency; }
    public String getStatus()    { return status; }

    public void setHabitId(int habitId)         { this.habitId = habitId; }
    public void setHabitName(String habitName)   { this.habitName = habitName; }
    public void setCategory(String category)     { this.category = category; }
    public void setFrequency(String frequency)   { this.frequency = frequency; }
    public void setStatus(String status)         { this.status = status; }

    @Override
    public String toString() {
        return "[" + status + "] " + habitName + " | " + category + " | " + frequency;
    }
}
