package com.example.attendancemanagementsystem;

public class ClassReportItem {
    private String rollNo;
    private String name;
    private int presentDays;
    private int absentDays;
    private double percentage;

    public ClassReportItem(String rollNo, String name) {
        this.rollNo = rollNo;
        this.name = name;
        this.presentDays = 0;
        this.absentDays = 0;
        this.percentage = 0;
    }

    public ClassReportItem(String rollNo, String name, int presentDays, int absentDays, double percentage) {
        this.rollNo = rollNo;
        this.name = name;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
        this.percentage = percentage;
    }

    // ------------------- Getters -------------------
    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
    public int getPresentDays() { return presentDays; }
    public int getAbsentDays() { return absentDays; }
    public void setPercentage(double percentage) { this.percentage = percentage; }

    public double getPercentage() { return percentage; }

    // ------------------- Increment Methods -------------------
    public void incrementPresent() {
        presentDays++;
        recalcPercentage();
    }

    public void incrementAbsent() {
        absentDays++;
        recalcPercentage();
    }

    // ------------------- Recalculate Percentage -------------------
    private void recalcPercentage() {
        int total = presentDays + absentDays;
        if (total > 0) {
            percentage = (presentDays * 100.0) / total;
        } else {
            percentage = 0;
        }
    }
}
