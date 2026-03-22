package com.personalfinance.backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class AnalyticsDto {

    private AnalyticsDto() {
    }

    public static class ExpenseSummary {
        private BigDecimal totalExpenses;
        private BigDecimal averageDaily;
        private long expenseCount;
        private BigDecimal minExpense;
        private BigDecimal maxExpense;
        private BigDecimal medianExpense;

        public ExpenseSummary(BigDecimal totalExpenses, BigDecimal averageDaily, long expenseCount,
                              BigDecimal minExpense, BigDecimal maxExpense, BigDecimal medianExpense) {
            this.totalExpenses = totalExpenses;
            this.averageDaily = averageDaily;
            this.expenseCount = expenseCount;
            this.minExpense = minExpense;
            this.maxExpense = maxExpense;
            this.medianExpense = medianExpense;
        }

        public BigDecimal getTotalExpenses() {
            return totalExpenses;
        }

        public BigDecimal getAverageDaily() {
            return averageDaily;
        }

        public long getExpenseCount() {
            return expenseCount;
        }

        public BigDecimal getMinExpense() {
            return minExpense;
        }

        public BigDecimal getMaxExpense() {
            return maxExpense;
        }

        public BigDecimal getMedianExpense() {
            return medianExpense;
        }
    }

    public static class CategoryBreakdown {
        private Long categoryId;
        private String categoryName;
        private String categoryColor;
        private String categoryIcon;
        private BigDecimal amount;
        private BigDecimal percentage = BigDecimal.ZERO;

        public CategoryBreakdown(Long categoryId, String categoryName, String categoryColor,
                                 String categoryIcon, BigDecimal amount) {
            this.categoryId = categoryId;
            this.categoryName = categoryName;
            this.categoryColor = categoryColor;
            this.categoryIcon = categoryIcon;
            this.amount = amount;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public String getCategoryColor() {
            return categoryColor;
        }

        public String getCategoryIcon() {
            return categoryIcon;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public BigDecimal getPercentage() {
            return percentage;
        }

        public void setPercentage(BigDecimal percentage) {
            this.percentage = percentage;
        }
    }

    public static class MonthlyTrend {
        private int month;
        private int year;
        private BigDecimal totalAmount;
        private int expenseCount;

        public MonthlyTrend(int month, int year, BigDecimal totalAmount, int expenseCount) {
            this.month = month;
            this.year = year;
            this.totalAmount = totalAmount;
            this.expenseCount = expenseCount;
        }

        public int getMonth() {
            return month;
        }

        public int getYear() {
            return year;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public int getExpenseCount() {
            return expenseCount;
        }
    }

    public static class BudgetPerformance {
    }

    public static class SpendingInsights {
        private ExpenseSummary expenseSummary;
        private CategoryBreakdown topCategory;
        private String insight;
        private String recommendation;
        private int categoryCount;

        public SpendingInsights(ExpenseSummary expenseSummary, CategoryBreakdown topCategory, String insight,
                                String recommendation, int categoryCount) {
            this.expenseSummary = expenseSummary;
            this.topCategory = topCategory;
            this.insight = insight;
            this.recommendation = recommendation;
            this.categoryCount = categoryCount;
        }

        public ExpenseSummary getExpenseSummary() {
            return expenseSummary;
        }

        public CategoryBreakdown getTopCategory() {
            return topCategory;
        }

        public String getInsight() {
            return insight;
        }

        public String getRecommendation() {
            return recommendation;
        }

        public int getCategoryCount() {
            return categoryCount;
        }
    }

    public static class TopCategory {
        private Long categoryId;
        private String categoryName;
        private BigDecimal amount;
        private BigDecimal percentage;

        public TopCategory(Long categoryId, String categoryName, BigDecimal amount, BigDecimal percentage) {
            this.categoryId = categoryId;
            this.categoryName = categoryName;
            this.amount = amount;
            this.percentage = percentage;
        }

        public Long getCategoryId() {
            return categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public BigDecimal getPercentage() {
            return percentage;
        }
    }

    public static class FrequencyAnalysis {
        private Map<Integer, Long> dayOfWeekFrequency;
        private Map<Integer, Long> hourOfDayFrequency;
        private int mostFrequentDay;
        private int mostFrequentHour;

        public FrequencyAnalysis(Map<Integer, Long> dayOfWeekFrequency, Map<Integer, Long> hourOfDayFrequency,
                                 int mostFrequentDay, int mostFrequentHour) {
            this.dayOfWeekFrequency = dayOfWeekFrequency;
            this.hourOfDayFrequency = hourOfDayFrequency;
            this.mostFrequentDay = mostFrequentDay;
            this.mostFrequentHour = mostFrequentHour;
        }

        public Map<Integer, Long> getDayOfWeekFrequency() {
            return dayOfWeekFrequency;
        }

        public Map<Integer, Long> getHourOfDayFrequency() {
            return hourOfDayFrequency;
        }

        public int getMostFrequentDay() {
            return mostFrequentDay;
        }

        public int getMostFrequentHour() {
            return mostFrequentHour;
        }
    }

    public static class BudgetVsActual {
        private BigDecimal budgetedAmount;
        private BigDecimal actualAmount;
        private BigDecimal variance;

        public BudgetVsActual(BigDecimal budgetedAmount, BigDecimal actualAmount, BigDecimal variance) {
            this.budgetedAmount = budgetedAmount;
            this.actualAmount = actualAmount;
            this.variance = variance;
        }

        public BigDecimal getBudgetedAmount() {
            return budgetedAmount;
        }

        public BigDecimal getActualAmount() {
            return actualAmount;
        }

        public BigDecimal getVariance() {
            return variance;
        }
    }

    public static class SavingsRate {
        private BigDecimal totalIncome;
        private BigDecimal totalExpenses;
        private BigDecimal savings;
        private BigDecimal savingsRate;

        public SavingsRate(BigDecimal totalIncome, BigDecimal totalExpenses, BigDecimal savings, BigDecimal savingsRate) {
            this.totalIncome = totalIncome;
            this.totalExpenses = totalExpenses;
            this.savings = savings;
            this.savingsRate = savingsRate;
        }

        public BigDecimal getTotalIncome() {
            return totalIncome;
        }

        public BigDecimal getTotalExpenses() {
            return totalExpenses;
        }

        public BigDecimal getSavings() {
            return savings;
        }

        public BigDecimal getSavingsRate() {
            return savingsRate;
        }
    }

    public static class RecurringExpenseAnalysis {
        private int recurringExpenseCount;
        private BigDecimal totalRecurringAmount;
        private BigDecimal percentageOfTotal;

        public RecurringExpenseAnalysis(int recurringExpenseCount, BigDecimal totalRecurringAmount, BigDecimal percentageOfTotal) {
            this.recurringExpenseCount = recurringExpenseCount;
            this.totalRecurringAmount = totalRecurringAmount;
            this.percentageOfTotal = percentageOfTotal;
        }

        public int getRecurringExpenseCount() {
            return recurringExpenseCount;
        }

        public BigDecimal getTotalRecurringAmount() {
            return totalRecurringAmount;
        }

        public BigDecimal getPercentageOfTotal() {
            return percentageOfTotal;
        }
    }

    public static class YearOverYearComparison {
        private int year;
        private BigDecimal currentYearTotal;
        private BigDecimal previousYearTotal;
        private BigDecimal change;
        private BigDecimal changePercentage;

        public YearOverYearComparison(int year, BigDecimal currentYearTotal, BigDecimal previousYearTotal,
                                      BigDecimal change, BigDecimal changePercentage) {
            this.year = year;
            this.currentYearTotal = currentYearTotal;
            this.previousYearTotal = previousYearTotal;
            this.change = change;
            this.changePercentage = changePercentage;
        }

        public int getYear() {
            return year;
        }

        public BigDecimal getCurrentYearTotal() {
            return currentYearTotal;
        }

        public BigDecimal getPreviousYearTotal() {
            return previousYearTotal;
        }

        public BigDecimal getChange() {
            return change;
        }

        public BigDecimal getChangePercentage() {
            return changePercentage;
        }
    }

    public static class CategoryTrendAnalysis {
        private String categoryName;
        private String trendDirection;
        private List<MonthlyTrend> monthlyTrends;

        public CategoryTrendAnalysis(String categoryName, String trendDirection, List<MonthlyTrend> monthlyTrends) {
            this.categoryName = categoryName;
            this.trendDirection = trendDirection;
            this.monthlyTrends = monthlyTrends;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public String getTrendDirection() {
            return trendDirection;
        }

        public List<MonthlyTrend> getMonthlyTrends() {
            return monthlyTrends;
        }
    }

    public static class GoalProgress {
        private String goalType;
        private BigDecimal targetAmount;
        private BigDecimal currentAmount;
        private BigDecimal remainingAmount;
        private BigDecimal progressPercentage;

        public GoalProgress(String goalType, BigDecimal targetAmount, BigDecimal currentAmount,
                            BigDecimal remainingAmount, BigDecimal progressPercentage) {
            this.goalType = goalType;
            this.targetAmount = targetAmount;
            this.currentAmount = currentAmount;
            this.remainingAmount = remainingAmount;
            this.progressPercentage = progressPercentage;
        }

        public String getGoalType() {
            return goalType;
        }

        public BigDecimal getTargetAmount() {
            return targetAmount;
        }

        public BigDecimal getCurrentAmount() {
            return currentAmount;
        }

        public BigDecimal getRemainingAmount() {
            return remainingAmount;
        }

        public BigDecimal getProgressPercentage() {
            return progressPercentage;
        }
    }
}
