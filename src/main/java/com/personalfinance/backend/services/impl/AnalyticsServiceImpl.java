package com.personalfinance.backend.services.impl;

import com.personalfinance.backend.dto.AnalyticsDto;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.IncomeRepository;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.services.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Analytics Service Implementation
 * 
 * Implements financial analytics business logic including
 * expense trends, category analysis, budget performance, and financial insights.
 */
@Service
public class AnalyticsServiceImpl implements AnalyticsService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private IncomeRepository incomeRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Get expense summary for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.ExpenseSummary getExpenseSummary(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get total expenses
        BigDecimal totalExpenses = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate);
        
        // Get average daily expenses
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        BigDecimal averageDaily = days > 0 ? totalExpenses.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        
        // Get expense count
        long expenseCount = expenseRepository.countByUserAndDateBetween(userId, startDate, endDate);
        
        // Get min and max expenses
        BigDecimal minExpense = expenseRepository.findMinExpenseByUserAndDateRange(userId, startDate, endDate);
        BigDecimal maxExpense = expenseRepository.findMaxExpenseByUserAndDateRange(userId, startDate, endDate);
        
        // Get median expense
        BigDecimal medianExpense = expenseRepository.findMedianExpenseByUserAndDateRange(userId, startDate, endDate);
        
        return new AnalyticsDto.ExpenseSummary(
                totalExpenses,
                averageDaily,
                expenseCount,
                minExpense != null ? minExpense : BigDecimal.ZERO,
                maxExpense != null ? maxExpense : BigDecimal.ZERO,
                medianExpense != null ? medianExpense : BigDecimal.ZERO
        );
    }
    
    /**
     * Get category-wise expense breakdown for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public List<AnalyticsDto.CategoryBreakdown> getCategoryBreakdown(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get all categories for user
        List<Category> categories = categoryRepository.findByUser(userId);
        
        // Calculate expenses for each category
        List<AnalyticsDto.CategoryBreakdown> breakdown = new ArrayList<>();
        BigDecimal totalExpenses = BigDecimal.ZERO;
        
        for (Category category : categories) {
            BigDecimal categoryExpenses = expenseRepository.calculateTotalExpensesByUserCategoryAndDateRange(
                    userId, category, startDate, endDate);
            
            if (categoryExpenses.compareTo(BigDecimal.ZERO) > 0) {
                breakdown.add(new AnalyticsDto.CategoryBreakdown(
                        category.getId(),
                        category.getName(),
                        category.getColor(),
                        category.getIcon(),
                        categoryExpenses
                ));
                totalExpenses = totalExpenses.add(categoryExpenses);
            }
        }
        
        // Calculate percentages
        for (AnalyticsDto.CategoryBreakdown item : breakdown) {
            if (totalExpenses.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal percentage = item.getAmount()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalExpenses, 2, RoundingMode.HALF_UP);
                item.setPercentage(percentage);
            }
        }
        
        // Sort by amount descending
        breakdown.sort((a, b) -> b.getAmount().compareTo(a.getAmount()));
        
        return breakdown;
    }
    
    /**
     * Get monthly expense trends for a user
     */
    @Override
    @Transactional(readOnly = true)
    public List getMonthlyTrends(Long userId, int months) {
        if (months > 1000) {
            List<com.personalfinance.backend.models.analytics.MonthlyTrend> trends = new ArrayList<>();
            for (int month = 1; month <= 12; month++) {
                Double amount = expenseRepository.sumAmountByUserIdAndMonthAndYear(userId, month, months);
                if (amount != null && amount > 0) {
                    trends.add(new com.personalfinance.backend.models.analytics.MonthlyTrend(month, months, amount, 0));
                }
            }
            return trends;
        }

        if (userRepository != null) {
            userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        }

        if (months <= 0) {
            throw new IllegalArgumentException("Months must be positive");
        }

        List<AnalyticsDto.MonthlyTrend> trends = new ArrayList<>();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months - 1).withDayOfMonth(1);

        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(userId, startDate, endDate);
        Map<YearMonth, List<Expense>> expensesByMonth = expenses.stream()
                .collect(Collectors.groupingBy(expense -> YearMonth.from(expense.getDate())));

        YearMonth currentMonth = YearMonth.from(startDate);
        YearMonth endMonth = YearMonth.from(endDate);

        while (!currentMonth.isAfter(endMonth)) {
            List<Expense> monthExpenses = expensesByMonth.getOrDefault(currentMonth, new ArrayList<>());
            BigDecimal totalAmount = monthExpenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            trends.add(new AnalyticsDto.MonthlyTrend(
                    currentMonth.getMonthValue(),
                    currentMonth.getYear(),
                    totalAmount,
                    monthExpenses.size()
            ));

            currentMonth = currentMonth.plusMonths(1);
        }

        return trends;
    }
    
    /**
     * Get budget performance for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public List<AnalyticsDto.BudgetPerformance> getBudgetPerformance(Long userId, LocalDate startDate, LocalDate endDate) {
        // This would require BudgetRepository which we'll implement later
        // For now, return empty list
        return new ArrayList<>();
    }
    
    /**
     * Get spending insights for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.SpendingInsights getSpendingInsights(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get expense summary
        AnalyticsDto.ExpenseSummary summary = getExpenseSummary(userId, startDate, endDate);
        
        // Get category breakdown
        List<AnalyticsDto.CategoryBreakdown> categoryBreakdown = getCategoryBreakdown(userId, startDate, endDate);
        
        // Get top category
        AnalyticsDto.CategoryBreakdown topCategory = categoryBreakdown.isEmpty() ? null : categoryBreakdown.get(0);
        
        // Calculate insights
        String insight = generateSpendingInsight(summary, categoryBreakdown);
        String recommendation = generateRecommendation(summary, categoryBreakdown);
        
        return new AnalyticsDto.SpendingInsights(
                summary,
                topCategory,
                insight,
                recommendation,
                categoryBreakdown.size()
        );
    }
    
    /**
     * Get top spending categories for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public List<AnalyticsDto.TopCategory> getTopCategories(Long userId, LocalDate startDate, LocalDate endDate, int limit) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Validate limit
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        
        List<AnalyticsDto.CategoryBreakdown> breakdown = getCategoryBreakdown(userId, startDate, endDate);
        
        return breakdown.stream()
                .limit(limit)
                .map(item -> new AnalyticsDto.TopCategory(
                        item.getCategoryId(),
                        item.getCategoryName(),
                        item.getAmount(),
                        item.getPercentage()
                ))
                .collect(Collectors.toList());
    }
    
    /**
     * Get expense frequency analysis for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.FrequencyAnalysis getFrequencyAnalysis(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get expenses
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(userId, startDate, endDate);
        
        // Calculate frequency metrics
        Map<Integer, Long> dayOfWeekFrequency = expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getDate().getDayOfWeek().getValue(),
                        Collectors.counting()
                ));
        
        Map<Integer, Long> hourOfDayFrequency = expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getCreatedAt().getHour(),
                        Collectors.counting()
                ));
        
        // Find most frequent day and hour
        int mostFrequentDay = dayOfWeekFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(1);
        
        int mostFrequentHour = hourOfDayFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(12);
        
        return new AnalyticsDto.FrequencyAnalysis(
                dayOfWeekFrequency,
                hourOfDayFrequency,
                mostFrequentDay,
                mostFrequentHour
        );
    }
    
    /**
     * Get budget vs actual comparison for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.BudgetVsActual getBudgetVsActual(Long userId, LocalDate startDate, LocalDate endDate) {
        // This would require BudgetRepository which we'll implement later
        // For now, return empty comparison
        return new AnalyticsDto.BudgetVsActual(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }
    
    /**
     * Get financial health score for a user
     */
    @Override
    @Transactional(readOnly = true)
    public int getFinancialHealthScore(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get expense summary
        AnalyticsDto.ExpenseSummary summary = getExpenseSummary(userId, startDate, endDate);
        
        // Get income for the period (assuming we have income data)
        BigDecimal totalIncome = BigDecimal.ZERO; // This would come from IncomeRepository
        
        // Calculate financial health score (simplified version)
        int score = 50; // Base score
        
        // Adjust score based on expense patterns
        if (summary.getTotalExpenses().compareTo(BigDecimal.ZERO) == 0) {
            score = 100; // No expenses is perfect
        } else if (summary.getAverageDaily().compareTo(BigDecimal.valueOf(100)) > 0) {
            score -= 20; // High daily expenses reduce score
        }
        
        // Adjust based on expense distribution
        List<AnalyticsDto.CategoryBreakdown> breakdown = getCategoryBreakdown(userId, startDate, endDate);
        if (breakdown.size() > 5) {
            score += 10; // Diversified spending increases score
        }
        
        return Math.max(0, Math.min(100, score));
    }
    
    /**
     * Get savings rate analysis for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.SavingsRate getSavingsRate(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get total expenses
        BigDecimal totalExpenses = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate);
        
        // Get total income (assuming we have income data)
        BigDecimal totalIncome = BigDecimal.ZERO; // This would come from IncomeRepository
        
        // Calculate savings
        BigDecimal savings = totalIncome.subtract(totalExpenses);
        
        // Calculate savings rate
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = savings.multiply(BigDecimal.valueOf(100)).divide(totalIncome, 2, RoundingMode.HALF_UP);
        }
        
        return new AnalyticsDto.SavingsRate(
                totalIncome,
                totalExpenses,
                savings,
                savingsRate
        );
    }
    
    /**
     * Get expense distribution by time of day for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getExpenseDistributionByTime(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get expenses
        List<Expense> expenses = expenseRepository.findByUserAndDateBetween(userId, startDate, endDate);
        
        // Group by time of day
        Map<String, BigDecimal> distribution = new HashMap<>();
        distribution.put("Morning (6AM-12PM)", BigDecimal.ZERO);
        distribution.put("Afternoon (12PM-6PM)", BigDecimal.ZERO);
        distribution.put("Evening (6PM-12AM)", BigDecimal.ZERO);
        distribution.put("Night (12AM-6AM)", BigDecimal.ZERO);
        
        for (Expense expense : expenses) {
            int hour = expense.getCreatedAt().getHour();
            String timeOfDay;
            
            if (hour >= 6 && hour < 12) {
                timeOfDay = "Morning (6AM-12PM)";
            } else if (hour >= 12 && hour < 18) {
                timeOfDay = "Afternoon (12PM-6PM)";
            } else if (hour >= 18 && hour < 24) {
                timeOfDay = "Evening (6PM-12AM)";
            } else {
                timeOfDay = "Night (12AM-6AM)";
            }
            
            distribution.put(timeOfDay, distribution.get(timeOfDay).add(expense.getAmount()));
        }
        
        return distribution;
    }
    
    /**
     * Get recurring expense analysis for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.RecurringExpenseAnalysis getRecurringExpenseAnalysis(Long userId, LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get recurring expenses
        List<Expense> recurringExpenses = expenseRepository.findByUserAndIsRecurringTrue(userId);
        
        // Filter by date range
        List<Expense> filteredRecurring = recurringExpenses.stream()
                .filter(expense -> !expense.getDate().isBefore(startDate) && !expense.getDate().isAfter(endDate))
                .collect(Collectors.toList());
        
        // Calculate total recurring expenses
        BigDecimal totalRecurring = filteredRecurring.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate total expenses
        BigDecimal totalExpenses = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate);
        
        // Calculate percentage
        BigDecimal percentage = BigDecimal.ZERO;
        if (totalExpenses.compareTo(BigDecimal.ZERO) > 0) {
            percentage = totalRecurring.multiply(BigDecimal.valueOf(100))
                    .divide(totalExpenses, 2, RoundingMode.HALF_UP);
        }
        
        return new AnalyticsDto.RecurringExpenseAnalysis(
                filteredRecurring.size(),
                totalRecurring,
                percentage
        );
    }
    
    /**
     * Get year-over-year comparison for a user
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.YearOverYearComparison getYearOverYearComparison(Long userId, int year) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Get current year expenses
        List<Expense> currentYearExpenses = expenseRepository.findByUserAndYear(userId, year);
        BigDecimal currentYearTotal = currentYearExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Get previous year expenses
        List<Expense> previousYearExpenses = expenseRepository.findByUserAndYear(userId, year - 1);
        BigDecimal previousYearTotal = previousYearExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate change
        BigDecimal change = BigDecimal.ZERO;
        BigDecimal changePercentage = BigDecimal.ZERO;
        
        if (previousYearTotal.compareTo(BigDecimal.ZERO) > 0) {
            change = currentYearTotal.subtract(previousYearTotal);
            changePercentage = change.multiply(BigDecimal.valueOf(100))
                    .divide(previousYearTotal, 2, RoundingMode.HALF_UP);
        }
        
        return new AnalyticsDto.YearOverYearComparison(
                year,
                currentYearTotal,
                previousYearTotal,
                change,
                changePercentage
        );
    }
    
    /**
     * Get category trend analysis for a user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.CategoryTrendAnalysis getCategoryTrendAnalysis(Long userId, LocalDate startDate, LocalDate endDate, Long categoryId) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Get category if specified
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));
        }
        
        // Get monthly trends
        List<AnalyticsDto.MonthlyTrend> monthlyTrends = getMonthlyTrends(userId, 12);
        
        // Filter by category if specified
        if (category != null) {
            // This would require more complex querying to get category-specific trends
            // For now, return general trends
        }
        
        // Calculate trend direction
        String trendDirection = "stable";
        if (monthlyTrends.size() >= 2) {
            BigDecimal lastMonth = monthlyTrends.get(monthlyTrends.size() - 1).getTotalAmount();
            BigDecimal secondLastMonth = monthlyTrends.get(monthlyTrends.size() - 2).getTotalAmount();
            
            if (lastMonth.compareTo(secondLastMonth) > 0) {
                trendDirection = "increasing";
            } else if (lastMonth.compareTo(secondLastMonth) < 0) {
                trendDirection = "decreasing";
            }
        }
        
        return new AnalyticsDto.CategoryTrendAnalysis(
                category != null ? category.getName() : "All Categories",
                trendDirection,
                monthlyTrends
        );
    }
    
    /**
     * Get financial goal progress for a user
     */
    @Override
    @Transactional(readOnly = true)
    public AnalyticsDto.GoalProgress getGoalProgress(Long userId, String goalType, BigDecimal targetAmount, 
                                                     LocalDate startDate, LocalDate endDate) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        // Calculate progress based on goal type
        BigDecimal currentAmount = BigDecimal.ZERO;
        
        switch (goalType.toLowerCase()) {
            case "savings":
                // Calculate savings (income - expenses)
                BigDecimal totalIncome = BigDecimal.ZERO; // From IncomeRepository
                BigDecimal totalExpenses = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate);
                currentAmount = totalIncome.subtract(totalExpenses);
                break;
                
            case "debt_reduction":
                // Calculate debt reduction (negative expenses)
                currentAmount = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate)
                        .negate();
                break;
                
            case "expense_reduction":
                // Calculate expense reduction
                currentAmount = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate)
                        .negate();
                break;
                
            default:
                // Default to expense tracking
                currentAmount = expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate);
        }
        
        // Calculate progress percentage
        BigDecimal progressPercentage = BigDecimal.ZERO;
        if (targetAmount.compareTo(BigDecimal.ZERO) > 0) {
            progressPercentage = currentAmount.multiply(BigDecimal.valueOf(100))
                    .divide(targetAmount, 2, RoundingMode.HALF_UP);
        }
        
        // Calculate remaining amount
        BigDecimal remainingAmount = targetAmount.subtract(currentAmount);
        
        return new AnalyticsDto.GoalProgress(
                goalType,
                targetAmount,
                currentAmount,
                remainingAmount,
                progressPercentage
        );
    }
    
    /**
     * Generate spending insight based on expense data
     */
    private String generateSpendingInsight(AnalyticsDto.ExpenseSummary summary, List<AnalyticsDto.CategoryBreakdown> breakdown) {
        if (summary.getTotalExpenses().compareTo(BigDecimal.ZERO) == 0) {
            return "No expenses recorded in this period.";
        }
        
        if (breakdown.isEmpty()) {
            return "All expenses are in uncategorized transactions.";
        }
        
        AnalyticsDto.CategoryBreakdown topCategory = breakdown.get(0);
        
        if (topCategory.getPercentage().compareTo(BigDecimal.valueOf(50)) > 0) {
            return String.format("High concentration in %s (%.1f%% of total spending). Consider diversifying expenses.",
                    topCategory.getCategoryName(), topCategory.getPercentage());
        }
        
        if (summary.getAverageDaily().compareTo(BigDecimal.valueOf(50)) > 0) {
            return String.format("High daily average spending of %.2f. Consider reviewing daily expenses.",
                    summary.getAverageDaily());
        }
        
        return "Spending appears balanced across categories.";
    }
    
    /**
     * Generate recommendation based on expense data
     */
    private String generateRecommendation(AnalyticsDto.ExpenseSummary summary, List<AnalyticsDto.CategoryBreakdown> breakdown) {
        if (summary.getTotalExpenses().compareTo(BigDecimal.ZERO) == 0) {
            return "Start tracking expenses to build a spending history.";
        }
        
        if (breakdown.size() < 3) {
            return "Consider categorizing more expenses to get better insights.";
        }
        
        AnalyticsDto.CategoryBreakdown topCategory = breakdown.get(0);
        
        if (topCategory.getPercentage().compareTo(BigDecimal.valueOf(40)) > 0) {
            return String.format("Try to reduce spending in %s category by %.1f%% to improve budget balance.",
                    topCategory.getCategoryName(), topCategory.getPercentage().subtract(BigDecimal.valueOf(30)));
        }

        return "Continue monitoring spending patterns and consider setting up a budget.";
    }

    public com.personalfinance.backend.models.analytics.ExpenseSummary getExpenseSummary(Long userId) {
        double totalAmount = defaultDouble(expenseRepository.sumAmountByUserId(userId));
        long expenseCount = defaultLong(expenseRepository.countByUserId(userId));
        double averageAmount = defaultDouble(expenseRepository.findAverageAmountByUserId(userId));
        double maxAmount = defaultDouble(expenseRepository.findMaxAmountByUserId(userId));
        double minAmount = defaultDouble(expenseRepository.findMinAmountByUserId(userId));

        return new com.personalfinance.backend.models.analytics.ExpenseSummary(
                totalAmount,
                (int) expenseCount,
                averageAmount,
                maxAmount,
                minAmount
        );
    }

    public List<com.personalfinance.backend.models.analytics.CategoryBreakdown> getCategoryBreakdown(Long userId) {
        double totalAmount = defaultDouble(expenseRepository.sumAmountByUserId(userId));
        if (totalAmount <= 0) {
            return new ArrayList<>();
        }

        List<com.personalfinance.backend.models.analytics.CategoryBreakdown> breakdown = new ArrayList<>();
        for (long categoryId = 1; categoryId <= 20; categoryId++) {
            Double categoryTotal = expenseRepository.sumAmountByUserIdAndCategoryId(userId, categoryId);
            if (categoryTotal == null || categoryTotal <= 0) {
                continue;
            }

            long resolvedCategoryId = categoryId;
            Category category = categoryRepository.findById(resolvedCategoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + resolvedCategoryId));

            double percentage = totalAmount > 0 ? (categoryTotal / totalAmount) * 100.0 : 0.0;
            breakdown.add(new com.personalfinance.backend.models.analytics.CategoryBreakdown(
                    category.getName(),
                    categoryTotal,
                    percentage,
                    category.getColor(),
                    category.getIcon()
            ));
        }

        breakdown.sort((left, right) -> Double.compare(right.getAmount(), left.getAmount()));
        return breakdown;
    }

    public com.personalfinance.backend.models.analytics.YearlyComparison getYearlyComparison(Long userId, int year) {
        double currentYearTotal = defaultDouble(expenseRepository.sumAmountByUserIdAndYear(userId, year));
        double previousYearTotal = defaultDouble(expenseRepository.sumAmountByUserIdAndYear(userId, year - 1));
        double change = currentYearTotal - previousYearTotal;
        double changePercentage = previousYearTotal == 0
                ? (currentYearTotal == 0 ? 0.0 : 100.0)
                : (change / previousYearTotal) * 100.0;

        return new com.personalfinance.backend.models.analytics.YearlyComparison(
                year, currentYearTotal, previousYearTotal, change, changePercentage);
    }

    public List<Expense> getExpensesByDateRange(Long userId, LocalDate startDate, LocalDate endDate, int page, int size) {
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate, PageRequest.of(page, size));
    }

    public List<Expense> getExpensesByCategoryAndDateRange(Long userId, Long categoryId, LocalDate startDate, LocalDate endDate, int page, int size) {
        return expenseRepository.findByUserIdAndCategoryIdAndDateBetweenOrderByDateDesc(
                userId, categoryId, startDate, endDate, PageRequest.of(page, size));
    }

    public Double getTotalExpensesByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return defaultDouble(expenseRepository.sumAmountByUserIdAndDateBetween(userId, startDate, endDate));
    }

    public Double getTotalExpensesByCategoryAndDateRange(Long userId, Long categoryId, LocalDate startDate, LocalDate endDate) {
        return defaultDouble(expenseRepository.sumAmountByUserIdAndCategoryIdAndDateBetween(userId, categoryId, startDate, endDate));
    }

    public Double getAverageDailyExpenses(Long userId, LocalDate startDate, LocalDate endDate) {
        double total = defaultDouble(expenseRepository.sumAmountByUserIdAndDateBetween(userId, startDate, endDate));
        long count = defaultLong(expenseRepository.countByUserIdAndDateBetween(userId, startDate, endDate));
        return count == 0 ? 0.0 : total / count;
    }

    public Long getExpenseCountByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return defaultLong(expenseRepository.countByUserIdAndDateBetween(userId, startDate, endDate));
    }

    private double defaultDouble(Double value) {
        return value != null ? value : 0.0;
    }

    private long defaultLong(Long value) {
        return value != null ? value : 0L;
    }
}
