package com.habittracker.model;

public class ProgressReport {

    private String period;
    private int    totalHabits;
    private int    completedHabits;
    private int    pendingHabits;
    private float  completionRate;

    public ProgressReport(String period, int total, int completed, int pending) {
        this.period          = period;
        this.totalHabits     = total;
        this.completedHabits = completed;
        this.pendingHabits   = pending;
        this.completionRate  = total > 0 ? (completed * 100.0f / total) : 0f;
    }

    public String getPeriod()          { return period; }
    public int    getTotalHabits()     { return totalHabits; }
    public int    getCompletedHabits() { return completedHabits; }
    public int    getPendingHabits()   { return pendingHabits; }
    public float  getCompletionRate()  { return completionRate; }

    public String generateReport() {
        return String.format(
            "Period: %s | Total: %d | Completed: %d | Pending: %d | Rate: %.1f%%",
            period, totalHabits, completedHabits, pendingHabits, completionRate
        );
    }
}
