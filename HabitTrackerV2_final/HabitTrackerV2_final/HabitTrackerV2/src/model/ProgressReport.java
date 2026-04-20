package model;

public class ProgressReport {
    private int    reportId;
    private String period;
    private float  completionRate;

    public ProgressReport(String period, float completionRate) {
        this.period         = period;
        this.completionRate = completionRate;
    }

    public ProgressReport(int reportId, String period, float completionRate) {
        this.reportId       = reportId;
        this.period         = period;
        this.completionRate = completionRate;
    }

    public int    getReportId()       { return reportId; }
    public String getPeriod()         { return period; }
    public float  getCompletionRate() { return completionRate; }

    public void setReportId(int reportId)           { this.reportId = reportId; }
    public void setPeriod(String period)             { this.period = period; }
    public void setCompletionRate(float rate)        { this.completionRate = rate; }

    public String generateReport() {
        return String.format("Period: %s | Completion Rate: %.1f%%", period, completionRate);
    }
}
