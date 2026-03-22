package com.personalfinance.backend.models.ai;

import java.util.List;

/**
 * Analysis of spending trends for a specific category over time.
 */
public class CategoryTrendAnalysis {
    private String categoryName;
    private String trendDirection;
    private List<MonthlyTrend> monthlyTrends;

    public CategoryTrendAnalysis() {}

    public CategoryTrendAnalysis(String categoryName, String trendDirection, List<MonthlyTrend> monthlyTrends) {
        this.categoryName = categoryName;
        this.trendDirection = trendDirection;
        this.monthlyTrends = monthlyTrends;
    }

    // Getters and Setters
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getTrendDirection() { return trendDirection; }
    public void setTrendDirection(String trendDirection) { this.trendDirection = trendDirection; }

    public List<MonthlyTrend> getMonthlyTrends() { return monthlyTrends; }
    public void setMonthlyTrends(List<MonthlyTrend> monthlyTrends) { this.monthlyTrends = monthlyTrends; }

    /**
     * Represents monthly spending data for trend analysis.
     */
    public static class MonthlyTrend {
        private int month;
        private int year;
        private double totalAmount;
        private int expenseCount;

        public MonthlyTrend() {}

        public MonthlyTrend(int month, int year, double totalAmount, int expenseCount) {
            this.month = month;
            this.year = year;
            this.totalAmount = totalAmount;
            this.expenseCount = expenseCount;
        }

        // Getters and Setters
        public int getMonth() { return month; }
        public void setMonth(int month) { this.month = month; }

        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }

        public double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

        public int getExpenseCount() { return expenseCount; }
        public void setExpenseCount(int expenseCount) { this.expenseCount = expenseCount; }
    }
}