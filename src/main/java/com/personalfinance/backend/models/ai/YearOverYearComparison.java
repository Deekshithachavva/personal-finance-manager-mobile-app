package com.personalfinance.backend.models.ai;

/**
 * Comparison of financial data year over year to identify trends.
 */
public class YearOverYearComparison {
    private int year;
    private double currentYearTotal;
    private double previousYearTotal;
    private double change;
    private double changePercentage;

    public YearOverYearComparison() {}

    public YearOverYearComparison(int year, double currentYearTotal, double previousYearTotal, 
                                double change, double changePercentage) {
        this.year = year;
        this.currentYearTotal = currentYearTotal;
        this.previousYearTotal = previousYearTotal;
        this.change = change;
        this.changePercentage = changePercentage;
    }

    // Getters and Setters
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getCurrentYearTotal() { return currentYearTotal; }
    public void setCurrentYearTotal(double currentYearTotal) { this.currentYearTotal = currentYearTotal; }

    public double getPreviousYearTotal() { return previousYearTotal; }
    public void setPreviousYearTotal(double previousYearTotal) { this.previousYearTotal = previousYearTotal; }

    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }

    public double getChangePercentage() { return changePercentage; }
    public void setChangePercentage(double changePercentage) { this.changePercentage = changePercentage; }
}