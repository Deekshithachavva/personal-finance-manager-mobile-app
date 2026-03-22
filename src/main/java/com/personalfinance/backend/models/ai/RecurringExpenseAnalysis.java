package com.personalfinance.backend.models.ai;

/**
 * Analysis of recurring expenses and their impact on the budget.
 */
public class RecurringExpenseAnalysis {
    private int recurringExpenseCount;
    private double totalRecurringAmount;
    private double percentageOfTotal;

    public RecurringExpenseAnalysis() {}

    public RecurringExpenseAnalysis(int recurringExpenseCount, double totalRecurringAmount, 
                                  double percentageOfTotal) {
        this.recurringExpenseCount = recurringExpenseCount;
        this.totalRecurringAmount = totalRecurringAmount;
        this.percentageOfTotal = percentageOfTotal;
    }

    // Getters and Setters
    public int getRecurringExpenseCount() { return recurringExpenseCount; }
    public void setRecurringExpenseCount(int recurringExpenseCount) { this.recurringExpenseCount = recurringExpenseCount; }

    public double getTotalRecurringAmount() { return totalRecurringAmount; }
    public void setTotalRecurringAmount(double totalRecurringAmount) { this.totalRecurringAmount = totalRecurringAmount; }

    public double getPercentageOfTotal() { return percentageOfTotal; }
    public void setPercentageOfTotal(double percentageOfTotal) { this.percentageOfTotal = percentageOfTotal; }
}