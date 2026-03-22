package com.personalfinance.backend.services.impl;

import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Income;
import com.personalfinance.backend.models.ai.CategoryBreakdown;
import com.personalfinance.backend.models.ai.CategoryTrendAnalysis;
import com.personalfinance.backend.models.ai.ExpenseSummary;
import com.personalfinance.backend.models.ai.RecurringExpenseAnalysis;
import com.personalfinance.backend.models.ai.SavingsRate;
import com.personalfinance.backend.models.ai.SpendingInsights;
import com.personalfinance.backend.models.ai.YearOverYearComparison;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.services.AiInsightsService;
import com.personalfinance.backend.services.IncomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiInsightsServiceImpl implements AiInsightsService {

    @Autowired(required = false)
    private IncomeService incomeService;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public SpendingInsights analyzeSpendingPatterns(Long userId, LocalDate startDate, LocalDate endDate) {
        double totalExpenses = defaultDouble(expenseRepository.sumAmountByUserId(userId));
        int expenseCount = (int) defaultLong(expenseRepository.countByUserId(userId));
        double averageAmount = defaultDouble(expenseRepository.findAverageAmountByUserId(userId));
        double maxExpense = defaultDouble(expenseRepository.findMaxAmountByUserId(userId));
        double minExpense = defaultDouble(expenseRepository.findMinAmountByUserId(userId));

        if (totalExpenses <= 0 && expenseCount == 0) {
            return createEmptyInsights();
        }

        CategoryBreakdown topCategory = findTopCategory(userId, totalExpenses);
        Map<String, Double> categorySpending = new LinkedHashMap<>();
        if (topCategory != null) {
            categorySpending.put(topCategory.getCategoryName(), topCategory.getAmount());
        }

        String insight = generateSpendingInsight(totalExpenses, averageAmount, categorySpending);
        String recommendation = generateRecommendation(totalExpenses, categorySpending, averageAmount);

        return new SpendingInsights(
                new ExpenseSummary(totalExpenses, averageAmount, expenseCount, minExpense, maxExpense, averageAmount),
                topCategory,
                insight,
                recommendation,
                categorySpending.size()
        );
    }

    @Override
    public List<CategoryTrendAnalysis> analyzeCategoryTrends(Long userId, Long categoryId, int months) {
        List<CategoryTrendAnalysis> trends = new ArrayList<>();
        int referenceYear = LocalDate.now().getYear();
        String categoryName = resolveCategoryName(categoryId != null ? categoryId : 1L);
        double previousAmount = 0.0;

        for (int month = 1; month <= 12; month++) {
            Double amount = expenseRepository.sumAmountByUserIdAndMonthAndYear(userId, month, referenceYear);
            if (amount == null || amount <= 0) {
                continue;
            }

            List<CategoryTrendAnalysis.MonthlyTrend> monthlyTrends = List.of(
                    new CategoryTrendAnalysis.MonthlyTrend(month, referenceYear, amount, 1)
            );
            String trendDirection = trends.isEmpty() || amount >= previousAmount ? "increasing" : "decreasing";
            trends.add(new CategoryTrendAnalysis(categoryName, trendDirection, monthlyTrends));
            previousAmount = amount;
        }

        return trends;
    }

    @Override
    public RecurringExpenseAnalysis analyzeRecurringExpenses(Long userId, int months) {
        long recurringCount = defaultLong(expenseRepository.countRecurringExpenses(userId, months));
        double totalRecurringAmount = defaultDouble(expenseRepository.sumRecurringExpenses(userId, months));
        double totalExpenses = defaultDouble(expenseRepository.sumAmountByUserId(userId));
        double percentageOfTotal = totalExpenses > 0 ? (totalRecurringAmount / totalExpenses) * 100 : 0;

        return new RecurringExpenseAnalysis((int) recurringCount, totalRecurringAmount, percentageOfTotal);
    }

    @Override
    public SavingsRate calculateSavingsRate(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Income> incomes = incomeService != null
                ? incomeService.getIncomesByUserId(userId, startDate, endDate)
                : Collections.emptyList();

        double totalIncome = incomes.stream().mapToDouble(income -> toDouble(income.getAmount())).sum();
        double totalExpenses = defaultDouble(expenseRepository.sumAmountByUserId(userId));
        double savings = totalIncome - totalExpenses;
        double savingsRate = totalIncome > 0 ? (savings / totalIncome) * 100 : 0;

        return new SavingsRate(totalIncome, totalExpenses, savings, savingsRate);
    }

    @Override
    public YearOverYearComparison compareYearOverYear(Long userId, int year) {
        double currentYearTotal = defaultDouble(expenseRepository.sumAmountByUserIdAndYear(userId, year));
        double previousYearTotal = defaultDouble(expenseRepository.sumAmountByUserIdAndYear(userId, year - 1));
        double change = currentYearTotal - previousYearTotal;
        double changePercentage = previousYearTotal > 0 ? (change / previousYearTotal) * 100
                : (currentYearTotal > 0 ? 100.0 : 0.0);

        return new YearOverYearComparison(year, currentYearTotal, previousYearTotal, change, changePercentage);
    }

    @Override
    public String generateBudgetRecommendations(Long userId, int targetMonth, int targetYear) {
        List<Double> historicalMonths = Arrays.asList(
                defaultDouble(expenseRepository.sumAmountByUserIdAndMonthAndYear(userId, Math.max(1, targetMonth - 1), targetYear)),
                defaultDouble(expenseRepository.sumAmountByUserIdAndMonthAndYear(userId, Math.max(1, targetMonth - 2), targetYear)),
                defaultDouble(expenseRepository.sumAmountByUserIdAndMonthAndYear(userId, Math.max(1, targetMonth - 3), targetYear))
        );

        double average = historicalMonths.stream()
                .filter(value -> value > 0)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        if (average <= 0) {
            return "There is no historical data available to build a budget recommendation.";
        }

        return "Budget recommendation: set a budget of $" + String.format("%.2f", average * 1.1)
                + " based on recent spending.";
    }

    @Override
    public List<String> detectSpendingAnomalies(Long userId, double threshold) {
        List<String> anomalies = new ArrayList<>();
        double average = defaultDouble(expenseRepository.findAverageAmountByUserId(userId));
        double standardDeviation = defaultDouble(expenseRepository.findStandardDeviationByUserId(userId));
        double maxAmount = defaultDouble(expenseRepository.findMaxAmountByUserId(userId));

        if (average <= 0 || maxAmount <= 0) {
            return anomalies;
        }

        if (maxAmount > average + (standardDeviation * threshold)) {
            anomalies.add("Unusual spending detected: $" + String.format("%.2f", maxAmount) + " exceeds your normal range.");
        }

        return anomalies;
    }

    @Override
    public List<Double> forecastSpending(Long userId, int monthsToForecast) {
        LocalDate now = LocalDate.now();
        List<Double> recentMonths = new ArrayList<>();
        for (int offset = 1; offset <= 3; offset++) {
            LocalDate candidate = now.minusMonths(offset);
            recentMonths.add(defaultDouble(
                    expenseRepository.sumAmountByUserIdAndMonthAndYear(userId, candidate.getMonthValue(), candidate.getYear())
            ));
        }

        double averageMonthly = recentMonths.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        List<Double> forecasts = new ArrayList<>();
        for (int i = 0; i < monthsToForecast; i++) {
            forecasts.add(averageMonthly);
        }
        return forecasts;
    }

    @Override
    public List<String> identifySavingsOpportunities(Long userId, String categoryFilter) {
        List<String> opportunities = new ArrayList<>();
        double totalExpenses = defaultDouble(expenseRepository.sumAmountByUserId(userId));
        if (totalExpenses <= 0) {
            return opportunities;
        }

        for (long categoryId = 1; categoryId <= 20; categoryId++) {
            Double amount = expenseRepository.sumAmountByUserIdAndCategoryId(userId, categoryId);
            if (amount == null || amount <= 0) {
                continue;
            }

            String categoryName = resolveCategoryName(categoryId);
            if (categoryFilter == null || categoryName.equals(categoryFilter)) {
                opportunities.add("Consider reducing spending in " + categoryName
                        + " by 10-15% to save $" + String.format("%.2f", amount * 0.15));
            }
            break;
        }

        return opportunities;
    }

    @Override
    public String analyzeSpendingFrequency(Long userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        long count = defaultLong(expenseRepository.countByUserIdAndDateBetween(userId, startDate, endDate));
        double total = defaultDouble(expenseRepository.sumAmountByUserIdAndDateBetween(userId, startDate, endDate));

        if (count == 0 || total == 0) {
            return "There is no spending data available to analyze frequency.";
        }

        return "Spending frequency analysis: " + count + " transactions over the selected period.";
    }

    private SpendingInsights createEmptyInsights() {
        return new SpendingInsights(
                new ExpenseSummary(0, 0, 0, 0, 0, 0),
                null,
                "No spending data available for analysis",
                "Start tracking your expenses to receive personalized insights",
                0
        );
    }

    private CategoryBreakdown findTopCategory(Long userId, double totalExpenses) {
        for (long categoryId = 1; categoryId <= 20; categoryId++) {
            Double categoryAmount = expenseRepository.sumAmountByUserIdAndCategoryId(userId, categoryId);
            if (categoryAmount == null || categoryAmount <= 0) {
                continue;
            }

            Category category = categoryRepository.findById(categoryId).orElse(null);
            String categoryName = category != null ? category.getName() : "Category " + categoryId;
            return new CategoryBreakdown(
                    category != null ? category.getId() : categoryId,
                    categoryName,
                    category != null ? category.getColor() : null,
                    category != null ? category.getIcon() : null,
                    categoryAmount,
                    totalExpenses > 0 ? (categoryAmount / totalExpenses) * 100 : 0.0
            );
        }
        return null;
    }

    private String resolveCategoryName(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElse("Food");
    }

    private String generateSpendingInsight(double totalExpenses, double averageDaily, Map<String, Double> categorySpending) {
        if (totalExpenses > 2000) {
            return "High spending detected. Consider reviewing your expenses for optimization opportunities.";
        }
        if (totalExpenses < 500) {
            return "Low spending period. This could indicate budgeting success or reduced activity.";
        }
        return "Moderate spending pattern. Your spending is within typical ranges.";
    }

    private String generateRecommendation(double totalExpenses, Map<String, Double> categorySpending, double averageDaily) {
        StringBuilder recommendation = new StringBuilder();

        if (totalExpenses > 1500) {
            recommendation.append("Consider setting up a budget to control spending. ");
        }

        String topCategory = categorySpending.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("");

        if (!topCategory.isEmpty()) {
            recommendation.append("Focus on reducing ").append(topCategory)
                    .append(" expenses to improve your financial health. ");
        }

        if (averageDaily > 50) {
            recommendation.append("Try to reduce daily spending by planning meals and avoiding impulse purchases.");
        }

        return recommendation.toString();
    }

    private double toDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : 0.0;
    }

    private double defaultDouble(Double value) {
        return value != null ? value : 0.0;
    }

    private long defaultLong(Long value) {
        return value != null ? value : 0L;
    }
}
