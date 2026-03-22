package com.personalfinance.backend.models.ai;

/**
 * Analysis of savings rate and financial health.
 */
public class SavingsRate {
    private double totalIncome;
    private double totalExpenses;
    private double savings;
    private double savingsRate;

    public SavingsRate() {}

    public SavingsRate(double totalIncome, double totalExpenses, double savings, double savingsRate) {
        this.totalIncome = totalIncome;
        this.totalExpenses = totalExpenses;
        this.savings = savings;
        this.savingsRate = savingsRate;
    }

    // Getters and Setters
    public double getTotalIncome() { return totalIncome; }
    public void setTotalIncome(double totalIncome) { this.totalIncome = totalIncome; }

    public double getTotalExpenses() { return totalExpenses; }
    public void setTotalExpenses(double totalExpenses) { this.totalExpenses = totalExpenses; }

    public double getSavings() { return savings; }
    public void setSavings(double savings) { this.savings = savings; }

    public double getSavingsRate() { return savingsRate; }
    public void setSavingsRate(double savingsRate) { this.savingsRate = savingsRate; }
}