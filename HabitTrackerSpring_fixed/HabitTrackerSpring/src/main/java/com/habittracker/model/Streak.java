package com.habittracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "streaks")
public class Streak {

    @Id
    private int habitId;

    @Column(nullable = false)
    private int currentStreak = 0;

    @Column(nullable = false)
    private int longestStreak = 0;

    public Streak() {}

    public Streak(int habitId) {
        this.habitId       = habitId;
        this.currentStreak = 0;
        this.longestStreak = 0;
    }

    public Streak(int habitId, int currentStreak, int longestStreak) {
        this.habitId       = habitId;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
    }

    public int getHabitId()       { return habitId; }
    public int getCurrentStreak() { return currentStreak; }
    public int getLongestStreak() { return longestStreak; }

    public void setHabitId(int habitId)           { this.habitId = habitId; }
    public void setCurrentStreak(int streak)       { this.currentStreak = streak; }
    public void setLongestStreak(int streak)       { this.longestStreak = streak; }

    public void increaseStreak() {
        currentStreak++;
        if (currentStreak > longestStreak) longestStreak = currentStreak;
    }

    public void resetStreak() { currentStreak = 0; }
}
