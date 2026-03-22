package com.personalfinance.backend.models.ai;

public class ExpenseSummary {
    private double totalExpenses;
    private double averageDaily;
    private int expenseCount;
    private double minExpense;
    private double maxExpense;
    private double medianExpense;

    public ExpenseSummary() {
    }

    public ExpenseSummary(double totalExpenses, double averageDaily, int expenseCount,
                          double minExpense, double maxExpense, double medianExpense) {
        this.totalExpenses = totalExpenses;
        this.averageDaily = averageDaily;
        this.expenseCount = expenseCount;
        this.minExpense = minExpense;
        this.maxExpense = maxExpense;
        this.medianExpense = medianExpense;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(double totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public double getTotalAmount() {
        return totalExpenses;
    }

    public double getAverageDaily() {
        return averageDaily;
    }

    public void setAverageDaily(double averageDaily) {
        this.averageDaily = averageDaily;
    }

    public double getAverageAmount() {
        return averageDaily;
    }

    public int getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(int expenseCount) {
        this.expenseCount = expenseCount;
    }

    public double getMinExpense() {
        return minExpense;
    }

    public double getMinAmount() {
        return minExpense;
    }

    public void setMinExpense(double minExpense) {
        this.minExpense = minExpense;
    }

    public double getMaxExpense() {
        return maxExpense;
    }

    public double getMaxAmount() {
        return maxExpense;
    }

    public void setMaxExpense(double maxExpense) {
        this.maxExpense = maxExpense;
    }

    public double getMedianExpense() {
        return medianExpense;
    }

    public void setMedianExpense(double medianExpense) {
        this.medianExpense = medianExpense;
    }
}
