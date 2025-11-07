package com.example.museumlist;

import java.util.Calendar;
import java.util.TimeZone;

public class Employee {

    // Bonus constants
    public static final double BONUS_RATE_HIGH = 0.05;  // 5%
    public static final double BONUS_RATE_MID  = 0.02;  // 2%
    public static final double THRESH_HIGH     = 3.5;
    public static final double THRESH_MID      = 2.0;

    private String name;
    private String id;
    private double salary;
    private String office;
    private String extension;
    private double performanceRating; // 0.0..5.0
    private int startYear;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getOffice() { return office; }
    public void setOffice(String office) { this.office = office; }

    public String getExtension() { return extension; }
    public void setExtension(String extension) { this.extension = extension; }

    public double getPerformanceRating() { return performanceRating; }
    public void setPerformanceRating(double performanceRating) { this.performanceRating = performanceRating; }

    public int getStartYear() { return startYear; }
    public void setStartYear(int startYear) { this.startYear = startYear; }

    public double getBonus() {
        if (performanceRating > THRESH_HIGH) {
            return salary * BONUS_RATE_HIGH;
        } else if (performanceRating >= THRESH_MID && performanceRating <= THRESH_HIGH) {
            return salary * BONUS_RATE_MID;
        } else {
            return 0.0;
        }
    }

    public int getYearsService() {
        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        int currentYear = cal.get(Calendar.YEAR);
        int diff = currentYear - startYear;
        return Math.max(0, diff);
    }
}
