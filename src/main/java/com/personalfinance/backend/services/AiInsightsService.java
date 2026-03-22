package com.personalfinance.backend.services;

import com.personalfinance.backend.models.ai.SpendingInsights;
import com.personalfinance.backend.models.ai.CategoryTrendAnalysis;
import com.personalfinance.backend.models.ai.RecurringExpenseAnalysis;
import com.personalfinance.backend.models.ai.SavingsRate;
import com.personalfinance.backend.models.ai.YearOverYearComparison;

import java.time.LocalDate;
import java.util.List;

/**
 * AI Insights Service for providing intelligent financial analysis and recommendations.
 * This service uses machine learning algorithms to analyze user spending patterns
 * and provide personalized insights.
 */
public interface AiInsightsService {

    /**
     * Analyzes user spending patterns and provides comprehensive insights.
     * 
     * @param userId The ID of the user
     * @param startDate Start date for analysis
     * @param endDate End date for analysis
     * @return SpendingInsights containing detailed analysis
     */
    SpendingInsights analyzeSpendingPatterns(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * Analyzes spending trends by category over time.
     * 
     * @param userId The ID of the user
     * @param categoryId Optional category ID to analyze specific category
     * @param months Number of months to analyze
     * @return List of category trend analyses
     */
    List<CategoryTrendAnalysis> analyzeCategoryTrends(Long userId, Long categoryId, int months);

    /**
     * Analyzes recurring expenses and identifies patterns.
     * 
     * @param userId The ID of the user
     * @param months Number of months to analyze
     * @return RecurringExpenseAnalysis with detailed breakdown
     */
    RecurringExpenseAnalysis analyzeRecurringExpenses(Long userId, int months);

    /**
     * Calculates savings rate and provides optimization recommendations.
     * 
     * @param userId The ID of the user
     * @param startDate Start date for analysis
     * @param endDate End date for analysis
     * @return SavingsRate analysis with recommendations
     */
    SavingsRate calculateSavingsRate(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * Compares spending year over year to identify trends.
     * 
     * @param userId The ID of the user
     * @param year The year to analyze
     * @return YearOverYearComparison with trend analysis
     */
    YearOverYearComparison compareYearOverYear(Long userId, int year);

    /**
     * Provides personalized budget recommendations based on historical data.
     * 
     * @param userId The ID of the user
     * @param targetMonth The month for which to create recommendations
     * @param targetYear The year for which to create recommendations
     * @return Budget recommendations
     */
    String generateBudgetRecommendations(Long userId, int targetMonth, int targetYear);

    /**
     * Detects unusual spending patterns that may indicate issues.
     * 
     * @param userId The ID of the user
     * @param threshold Multiplier for average spending to detect anomalies
     * @return List of anomaly alerts
     */
    List<String> detectSpendingAnomalies(Long userId, double threshold);

    /**
     * Forecasts future spending based on historical patterns.
     * 
     * @param userId The ID of the user
     * @param monthsToForecast Number of months to forecast
     * @return Forecasted spending amounts
     */
    List<Double> forecastSpending(Long userId, int monthsToForecast);

    /**
     * Identifies potential savings opportunities.
     * 
     * @param userId The ID of the user
     * @param categoryFilter Optional category to focus analysis on
     * @return List of savings opportunities
     */
    List<String> identifySavingsOpportunities(Long userId, String categoryFilter);

    /**
     * Analyzes spending frequency and timing patterns.
     * 
     * @param userId The ID of the user
     * @param days Number of days to analyze
     * @return Frequency analysis results
     */
    String analyzeSpendingFrequency(Long userId, int days);
}