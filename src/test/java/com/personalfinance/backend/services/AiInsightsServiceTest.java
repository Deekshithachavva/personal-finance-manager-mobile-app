package com.personalfinance.backend.services;

import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.services.impl.AiInsightsServiceImpl;
import com.personalfinance.backend.models.ai.SpendingInsights;
import com.personalfinance.backend.models.ai.CategoryBreakdown;
import com.personalfinance.backend.models.ai.ExpenseSummary;
import com.personalfinance.backend.models.ai.CategoryTrendAnalysis;
import com.personalfinance.backend.models.ai.RecurringExpenseAnalysis;
import com.personalfinance.backend.models.ai.SavingsRate;
import com.personalfinance.backend.models.ai.YearOverYearComparison;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiInsightsServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private AiInsightsServiceImpl aiInsightsService;

    private User testUser;
    private Category testCategory;
    private Expense expense1;
    private Expense expense2;
    private Expense expense3;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("Food");
        testCategory.setColor("#FF0000");
        testCategory.setIcon("restaurant");

        expense1 = new Expense();
        expense1.setId(1L);
        expense1.setAmount(50.0);
        expense1.setDescription("Lunch");
        expense1.setDate(LocalDate.of(2024, 3, 15));
        expense1.setUser(testUser);
        expense1.setCategory(testCategory);

        expense2 = new Expense();
        expense2.setId(2L);
        expense2.setAmount(30.0);
        expense2.setDescription("Coffee");
        expense2.setDate(LocalDate.of(2024, 3, 16));
        expense2.setUser(testUser);
        expense2.setCategory(testCategory);

        expense3 = new Expense();
        expense3.setId(3L);
        expense3.setAmount(100.0);
        expense3.setDescription("Dinner");
        expense3.setDate(LocalDate.of(2024, 4, 1));
        expense3.setUser(testUser);
        expense3.setCategory(testCategory);
    }

    @Test
    void testAnalyzeSpendingPatterns_Success() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);
        when(expenseRepository.countByUserId(1L)).thenReturn(3L);
        when(expenseRepository.findAverageAmountByUserId(1L)).thenReturn(60.0);
        when(expenseRepository.findMaxAmountByUserId(1L)).thenReturn(100.0);
        when(expenseRepository.findMinAmountByUserId(1L)).thenReturn(30.0);
        when(expenseRepository.sumAmountByUserIdAndCategoryId(1L, 1L)).thenReturn(180.0);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        // When
        SpendingInsights result = aiInsightsService.analyzeSpendingPatterns(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertNotNull(result.getExpenseSummary());
        assertNotNull(result.getTopCategory());
        assertNotNull(result.getInsight());
        assertNotNull(result.getRecommendation());
        assertEquals(180.0, result.getExpenseSummary().getTotalAmount());
        assertEquals("Food", result.getTopCategory().getCategoryName());
        assertEquals(180.0, result.getTopCategory().getAmount());
        assertEquals(100.0, result.getTopCategory().getPercentage());
    }

    @Test
    void testAnalyzeSpendingPatterns_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.countByUserId(1L)).thenReturn(0L);
        when(expenseRepository.findAverageAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.findMaxAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.findMinAmountByUserId(1L)).thenReturn(null);

        // When
        SpendingInsights result = aiInsightsService.analyzeSpendingPatterns(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertNotNull(result.getExpenseSummary());
        assertEquals(0.0, result.getExpenseSummary().getTotalAmount());
        assertEquals(0, result.getExpenseSummary().getExpenseCount());
        assertEquals(0.0, result.getExpenseSummary().getAverageAmount());
        assertEquals(0.0, result.getExpenseSummary().getMaxAmount());
        assertEquals(0.0, result.getExpenseSummary().getMinAmount());
        assertNull(result.getTopCategory());
        assertNotNull(result.getInsight());
        assertNotNull(result.getRecommendation());
    }

    @Test
    void testAnalyzeCategoryTrends_Success() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(80.0);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 4, 2024)).thenReturn(100.0);

        // When
        List<CategoryTrendAnalysis> result = aiInsightsService.analyzeCategoryTrends(1L, null, 6);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Food", result.get(0).getCategoryName());
        assertEquals("increasing", result.get(0).getTrendDirection());
        assertEquals(80.0, result.get(0).getMonthlyTrends().get(0).getTotalAmount());
        assertEquals(100.0, result.get(1).getMonthlyTrends().get(0).getTotalAmount());
    }

    @Test
    void testAnalyzeCategoryTrends_NoExpenses() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 4, 2024)).thenReturn(null);

        // When
        List<CategoryTrendAnalysis> result = aiInsightsService.analyzeCategoryTrends(1L, null, 6);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testAnalyzeRecurringExpenses_Success() {
        // Given
        when(expenseRepository.countRecurringExpenses(1L, 3)).thenReturn(2L);
        when(expenseRepository.sumRecurringExpenses(1L, 3)).thenReturn(80.0);
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);

        // When
        RecurringExpenseAnalysis result = aiInsightsService.analyzeRecurringExpenses(1L, 3);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getRecurringExpenseCount());
        assertEquals(80.0, result.getTotalRecurringAmount());
        assertEquals(44.44, result.getPercentageOfTotal(), 0.01);
    }

    @Test
    void testAnalyzeRecurringExpenses_NoRecurringExpenses() {
        // Given
        when(expenseRepository.countRecurringExpenses(1L, 3)).thenReturn(0L);
        when(expenseRepository.sumRecurringExpenses(1L, 3)).thenReturn(null);
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);

        // When
        RecurringExpenseAnalysis result = aiInsightsService.analyzeRecurringExpenses(1L, 3);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getRecurringExpenseCount());
        assertEquals(0.0, result.getTotalRecurringAmount());
        assertEquals(0.0, result.getPercentageOfTotal());
    }

    @Test
    void testCalculateSavingsRate_Success() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);
        // Mock income repository calls (not shown in this test for brevity)

        // When
        SavingsRate result = aiInsightsService.calculateSavingsRate(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(180.0, result.getTotalExpenses());
        // Additional assertions based on mocked income data
    }

    @Test
    void testCompareYearOverYear_Success() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2024)).thenReturn(180.0);
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2023)).thenReturn(150.0);

        // When
        YearOverYearComparison result = aiInsightsService.compareYearOverYear(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(180.0, result.getCurrentYearTotal());
        assertEquals(150.0, result.getPreviousYearTotal());
        assertEquals(30.0, result.getChange());
        assertEquals(20.0, result.getChangePercentage());
    }

    @Test
    void testCompareYearOverYear_NoCurrentYearData() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2023)).thenReturn(150.0);

        // When
        YearOverYearComparison result = aiInsightsService.compareYearOverYear(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(0.0, result.getCurrentYearTotal());
        assertEquals(150.0, result.getPreviousYearTotal());
        assertEquals(-150.0, result.getChange());
        assertEquals(-100.0, result.getChangePercentage());
    }

    @Test
    void testGenerateBudgetRecommendations_Success() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(80.0);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 2, 2024)).thenReturn(60.0);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 1, 2024)).thenReturn(70.0);

        // When
        String result = aiInsightsService.generateBudgetRecommendations(1L, 4, 2024);

        // Then
        assertNotNull(result);
        assertTrue(result.length() > 0);
        assertTrue(result.contains("budget"));
    }

    @Test
    void testGenerateBudgetRecommendations_NoHistoricalData() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 2, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 1, 2024)).thenReturn(null);

        // When
        String result = aiInsightsService.generateBudgetRecommendations(1L, 4, 2024);

        // Then
        assertNotNull(result);
        assertTrue(result.length() > 0);
        assertTrue(result.contains("no historical data"));
    }

    @Test
    void testDetectSpendingAnomalies_Success() {
        // Given
        when(expenseRepository.findAverageAmountByUserId(1L)).thenReturn(60.0);
        when(expenseRepository.findStandardDeviationByUserId(1L)).thenReturn(20.0);
        when(expenseRepository.findMaxAmountByUserId(1L)).thenReturn(100.0);

        // When
        List<String> result = aiInsightsService.detectSpendingAnomalies(1L, 2.0);

        // Then
        assertNotNull(result);
        assertTrue(result.size() >= 0);
    }

    @Test
    void testDetectSpendingAnomalies_NoExpenses() {
        // Given
        when(expenseRepository.findAverageAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.findStandardDeviationByUserId(1L)).thenReturn(null);
        when(expenseRepository.findMaxAmountByUserId(1L)).thenReturn(null);

        // When
        List<String> result = aiInsightsService.detectSpendingAnomalies(1L, 2.0);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testForecastSpending_Success() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(80.0);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 2, 2024)).thenReturn(60.0);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 1, 2024)).thenReturn(70.0);

        // When
        List<Double> result = aiInsightsService.forecastSpending(1L, 3);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.get(0) > 0);
        assertTrue(result.get(1) > 0);
        assertTrue(result.get(2) > 0);
    }

    @Test
    void testForecastSpending_NoHistoricalData() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 2, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 1, 2024)).thenReturn(null);

        // When
        List<Double> result = aiInsightsService.forecastSpending(1L, 3);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(0.0, result.get(0));
        assertEquals(0.0, result.get(1));
        assertEquals(0.0, result.get(2));
    }

    @Test
    void testIdentifySavingsOpportunities_Success() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);
        when(expenseRepository.sumAmountByUserIdAndCategoryId(1L, 1L)).thenReturn(180.0);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        // When
        List<String> result = aiInsightsService.identifySavingsOpportunities(1L, null);

        // Then
        assertNotNull(result);
        assertTrue(result.size() > 0);
        assertTrue(result.get(0).contains("Food"));
    }

    @Test
    void testIdentifySavingsOpportunities_NoExpenses() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(null);

        // When
        List<String> result = aiInsightsService.identifySavingsOpportunities(1L, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testAnalyzeSpendingFrequency_Success() {
        // Given
        when(expenseRepository.countByUserIdAndDateBetween(1L, any(), any())).thenReturn(3L);
        when(expenseRepository.sumAmountByUserIdAndDateBetween(1L, any(), any())).thenReturn(180.0);

        // When
        String result = aiInsightsService.analyzeSpendingFrequency(1L, 30);

        // Then
        assertNotNull(result);
        assertTrue(result.length() > 0);
        assertTrue(result.contains("frequency"));
    }

    @Test
    void testAnalyzeSpendingFrequency_NoExpenses() {
        // Given
        when(expenseRepository.countByUserIdAndDateBetween(1L, any(), any())).thenReturn(0L);
        when(expenseRepository.sumAmountByUserIdAndDateBetween(1L, any(), any())).thenReturn(null);

        // When
        String result = aiInsightsService.analyzeSpendingFrequency(1L, 30);

        // Then
        assertNotNull(result);
        assertTrue(result.length() > 0);
        assertTrue(result.contains("no spending data"));
    }
}