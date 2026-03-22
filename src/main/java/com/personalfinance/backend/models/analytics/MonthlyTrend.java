package com.personalfinance.backend.models.analytics;

public class MonthlyTrend {
    private int month;
    private int year;
    private double totalAmount;
    private int expenseCount;

    public MonthlyTrend() {
    }

    public MonthlyTrend(int month, int year, double totalAmount, int expenseCount) {
        this.month = month;
        this.year = year;
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(int expenseCount) {
        this.expenseCount = expenseCount;
    }
}
