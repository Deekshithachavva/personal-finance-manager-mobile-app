package com.personalfinance.backend.models.analytics;

public class ExpenseSummary {
    private double totalAmount;
    private int expenseCount;
    private double averageAmount;
    private double maxAmount;
    private double minAmount;

    public ExpenseSummary() {
    }

    public ExpenseSummary(double totalAmount, int expenseCount, double averageAmount, double maxAmount, double minAmount) {
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
        this.averageAmount = averageAmount;
        this.maxAmount = maxAmount;
        this.minAmount = minAmount;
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

    public double getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(double averageAmount) {
        this.averageAmount = averageAmount;
    }

    public double getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(double maxAmount) {
        this.maxAmount = maxAmount;
    }

    public double getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(double minAmount) {
        this.minAmount = minAmount;
    }
}
