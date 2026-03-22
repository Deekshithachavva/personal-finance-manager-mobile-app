package com.personalfinance.backend.services;

import com.personalfinance.backend.dto.AnalyticsDto;
import com.personalfinance.backend.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Analytics Service Interface
 * 
 * Defines business logic operations for financial analytics including
 * expense trends, category analysis, budget performance, and financial insights.
 */
public interface AnalyticsService {
    
    /**
     * Get expense summary for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return expense summary analytics
     */
    AnalyticsDto.ExpenseSummary getExpenseSummary(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get category-wise expense breakdown for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return category breakdown analytics
     */
    List<AnalyticsDto.CategoryBreakdown> getCategoryBreakdown(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get monthly expense trends for a user
     * 
     * @param userId the user ID
     * @param months number of months to analyze
     * @return monthly trends analytics
     */
    List<AnalyticsDto.MonthlyTrend> getMonthlyTrends(Long userId, int months);
    
    /**
     * Get budget performance for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return budget performance analytics
     */
    List<AnalyticsDto.BudgetPerformance> getBudgetPerformance(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get spending insights for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return spending insights analytics
     */
    AnalyticsDto.SpendingInsights getSpendingInsights(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get top spending categories for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param limit number of top categories to return
     * @return top categories analytics
     */
    List<AnalyticsDto.TopCategory> getTopCategories(Long userId, LocalDate startDate, LocalDate endDate, int limit);
    
    /**
     * Get expense frequency analysis for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return frequency analysis analytics
     */
    AnalyticsDto.FrequencyAnalysis getFrequencyAnalysis(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get budget vs actual comparison for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return budget vs actual comparison
     */
    AnalyticsDto.BudgetVsActual getBudgetVsActual(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get financial health score for a user
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return financial health score (0-100)
     */
    int getFinancialHealthScore(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get savings rate analysis for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return savings rate analysis
     */
    AnalyticsDto.SavingsRate getSavingsRate(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get expense distribution by time of day for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return time distribution analytics
     */
    Map<String, BigDecimal> getExpenseDistributionByTime(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get recurring expense analysis for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return recurring expense analysis
     */
    AnalyticsDto.RecurringExpenseAnalysis getRecurringExpenseAnalysis(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Get year-over-year comparison for a user
     * 
     * @param userId the user ID
     * @param year the year to analyze
     * @return year-over-year comparison analytics
     */
    AnalyticsDto.YearOverYearComparison getYearOverYearComparison(Long userId, int year);
    
    /**
     * Get category trend analysis for a user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param categoryId optional category ID to focus on
     * @return category trend analysis
     */
    AnalyticsDto.CategoryTrendAnalysis getCategoryTrendAnalysis(Long userId, LocalDate startDate, LocalDate endDate, Long categoryId);
    
    /**
     * Get financial goal progress for a user
     * 
     * @param userId the user ID
     * @param goalType the type of financial goal
     * @param targetAmount the target amount for the goal
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return goal progress analytics
     */
    AnalyticsDto.GoalProgress getGoalProgress(Long userId, String goalType, BigDecimal targetAmount, 
                                             LocalDate startDate, LocalDate endDate);
}