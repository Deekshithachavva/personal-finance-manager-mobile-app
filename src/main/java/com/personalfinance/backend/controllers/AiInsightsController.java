package com.personalfinance.backend.controllers;

import com.personalfinance.backend.models.ai.SpendingInsights;
import com.personalfinance.backend.models.ai.CategoryTrendAnalysis;
import com.personalfinance.backend.models.ai.RecurringExpenseAnalysis;
import com.personalfinance.backend.models.ai.SavingsRate;
import com.personalfinance.backend.models.ai.YearOverYearComparison;
import com.personalfinance.backend.services.AiInsightsService;
import com.personalfinance.backend.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller for AI-powered financial insights and analysis.
 * Provides endpoints for intelligent spending analysis, trend detection,
 * and personalized financial recommendations.
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiInsightsController {

    @Autowired
    private AiInsightsService aiInsightsService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Analyzes user spending patterns and provides comprehensive insights.
     * 
     * @param request HTTP request containing JWT token
     * @param startDate Start date for analysis
     * @param endDate End date for analysis
     * @return Spending insights with analysis and recommendations
     */
    @GetMapping("/insights/spending-patterns")
    public ResponseEntity<SpendingInsights> analyzeSpendingPatterns(
            HttpServletRequest request,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        
        Long userId = getUserIdFromToken(request);
        SpendingInsights insights = aiInsightsService.analyzeSpendingPatterns(userId, startDate, endDate);
        return ResponseEntity.ok(insights);
    }

    /**
     * Analyzes spending trends by category over time.
     * 
     * @param request HTTP request containing JWT token
     * @param categoryId Optional category ID to analyze specific category
     * @param months Number of months to analyze
     * @return List of category trend analyses
     */
    @GetMapping("/insights/category-trends")
    public ResponseEntity<List<CategoryTrendAnalysis>> analyzeCategoryTrends(
            HttpServletRequest request,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "6") int months) {
        
        Long userId = getUserIdFromToken(request);
        List<CategoryTrendAnalysis> trends = aiInsightsService.analyzeCategoryTrends(userId, categoryId, months);
        return ResponseEntity.ok(trends);
    }

    /**
     * Analyzes recurring expenses and identifies patterns.
     * 
     * @param request HTTP request containing JWT token
     * @param months Number of months to analyze
     * @return Recurring expense analysis with detailed breakdown
     */
    @GetMapping("/insights/recurring-expenses")
    public ResponseEntity<RecurringExpenseAnalysis> analyzeRecurringExpenses(
            HttpServletRequest request,
            @RequestParam(defaultValue = "3") int months) {
        
        Long userId = getUserIdFromToken(request);
        RecurringExpenseAnalysis analysis = aiInsightsService.analyzeRecurringExpenses(userId, months);
        return ResponseEntity.ok(analysis);
    }

    /**
     * Calculates savings rate and provides optimization recommendations.
     * 
     * @param request HTTP request containing JWT token
     * @param startDate Start date for analysis
     * @param endDate End date for analysis
     * @return Savings rate analysis with recommendations
     */
    @GetMapping("/insights/savings-rate")
    public ResponseEntity<SavingsRate> calculateSavingsRate(
            HttpServletRequest request,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        
        Long userId = getUserIdFromToken(request);
        SavingsRate savingsRate = aiInsightsService.calculateSavingsRate(userId, startDate, endDate);
        return ResponseEntity.ok(savingsRate);
    }

    /**
     * Compares spending year over year to identify trends.
     * 
     * @param request HTTP request containing JWT token
     * @param year The year to analyze
     * @return Year over year comparison with trend analysis
     */
    @GetMapping("/insights/year-over-year")
    public ResponseEntity<YearOverYearComparison> compareYearOverYear(
            HttpServletRequest request,
            @RequestParam int year) {
        
        Long userId = getUserIdFromToken(request);
        YearOverYearComparison comparison = aiInsightsService.compareYearOverYear(userId, year);
        return ResponseEntity.ok(comparison);
    }

    /**
     * Provides personalized budget recommendations based on historical data.
     * 
     * @param request HTTP request containing JWT token
     * @param targetMonth The month for which to create recommendations
     * @param targetYear The year for which to create recommendations
     * @return Budget recommendations as text
     */
    @GetMapping("/recommendations/budget")
    public ResponseEntity<String> generateBudgetRecommendations(
            HttpServletRequest request,
            @RequestParam int targetMonth,
            @RequestParam int targetYear) {
        
        Long userId = getUserIdFromToken(request);
        String recommendations = aiInsightsService.generateBudgetRecommendations(userId, targetMonth, targetYear);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * Detects unusual spending patterns that may indicate issues.
     * 
     * @param request HTTP request containing JWT token
     * @param threshold Multiplier for average spending to detect anomalies (default: 2.0)
     * @return List of anomaly alerts
     */
    @GetMapping("/anomalies/detect")
    public ResponseEntity<List<String>> detectSpendingAnomalies(
            HttpServletRequest request,
            @RequestParam(defaultValue = "2.0") double threshold) {
        
        Long userId = getUserIdFromToken(request);
        List<String> anomalies = aiInsightsService.detectSpendingAnomalies(userId, threshold);
        return ResponseEntity.ok(anomalies);
    }

    /**
     * Forecasts future spending based on historical patterns.
     * 
     * @param request HTTP request containing JWT token
     * @param monthsToForecast Number of months to forecast (default: 3)
     * @return Forecasted spending amounts for each month
     */
    @GetMapping("/forecast/spending")
    public ResponseEntity<List<Double>> forecastSpending(
            HttpServletRequest request,
            @RequestParam(defaultValue = "3") int monthsToForecast) {
        
        Long userId = getUserIdFromToken(request);
        List<Double> forecasts = aiInsightsService.forecastSpending(userId, monthsToForecast);
        return ResponseEntity.ok(forecasts);
    }

    /**
     * Identifies potential savings opportunities.
     * 
     * @param request HTTP request containing JWT token
     * @param categoryFilter Optional category to focus analysis on
     * @return List of savings opportunities
     */
    @GetMapping("/opportunities/savings")
    public ResponseEntity<List<String>> identifySavingsOpportunities(
            HttpServletRequest request,
            @RequestParam(required = false) String categoryFilter) {
        
        Long userId = getUserIdFromToken(request);
        List<String> opportunities = aiInsightsService.identifySavingsOpportunities(userId, categoryFilter);
        return ResponseEntity.ok(opportunities);
    }

    /**
     * Analyzes spending frequency and timing patterns.
     * 
     * @param request HTTP request containing JWT token
     * @param days Number of days to analyze (default: 30)
     * @return Frequency analysis results as text
     */
    @GetMapping("/analysis/frequency")
    public ResponseEntity<String> analyzeSpendingFrequency(
            HttpServletRequest request,
            @RequestParam(defaultValue = "30") int days) {
        
        Long userId = getUserIdFromToken(request);
        String analysis = aiInsightsService.analyzeSpendingFrequency(userId, days);
        return ResponseEntity.ok(analysis);
    }

    /**
     * Gets user ID from JWT token in request header.
     * 
     * @param request HTTP request containing JWT token
     * @return User ID extracted from token
     */
    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("Invalid JWT token");
    }
}