package com.personalfinance.backend.services;

import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.services.impl.AnalyticsServiceImpl;
import com.personalfinance.backend.models.analytics.ExpenseSummary;
import com.personalfinance.backend.models.analytics.CategoryBreakdown;
import com.personalfinance.backend.models.analytics.MonthlyTrend;
import com.personalfinance.backend.models.analytics.YearlyComparison;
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
class AnalyticsServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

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
    void testGetExpenseSummary_Success() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);
        when(expenseRepository.countByUserId(1L)).thenReturn(3L);
        when(expenseRepository.findAverageAmountByUserId(1L)).thenReturn(60.0);
        when(expenseRepository.findMaxAmountByUserId(1L)).thenReturn(100.0);
        when(expenseRepository.findMinAmountByUserId(1L)).thenReturn(30.0);

        // When
        ExpenseSummary result = analyticsService.getExpenseSummary(1L);

        // Then
        assertNotNull(result);
        assertEquals(180.0, result.getTotalAmount());
        assertEquals(3, result.getExpenseCount());
        assertEquals(60.0, result.getAverageAmount());
        assertEquals(100.0, result.getMaxAmount());
        assertEquals(30.0, result.getMinAmount());
    }

    @Test
    void testGetExpenseSummary_NoExpenses() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.countByUserId(1L)).thenReturn(0L);
        when(expenseRepository.findAverageAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.findMaxAmountByUserId(1L)).thenReturn(null);
        when(expenseRepository.findMinAmountByUserId(1L)).thenReturn(null);

        // When
        ExpenseSummary result = analyticsService.getExpenseSummary(1L);

        // Then
        assertNotNull(result);
        assertEquals(0.0, result.getTotalAmount());
        assertEquals(0, result.getExpenseCount());
        assertEquals(0.0, result.getAverageAmount());
        assertEquals(0.0, result.getMaxAmount());
        assertEquals(0.0, result.getMinAmount());
    }

    @Test
    void testGetCategoryBreakdown_Success() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);
        when(expenseRepository.sumAmountByUserIdAndCategoryId(1L, 1L)).thenReturn(180.0);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        // When
        List<CategoryBreakdown> result = analyticsService.getCategoryBreakdown(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Food", result.get(0).getCategoryName());
        assertEquals(180.0, result.get(0).getAmount());
        assertEquals(100.0, result.get(0).getPercentage());
        assertEquals("#FF0000", result.get(0).getCategoryColor());
        assertEquals("restaurant", result.get(0).getCategoryIcon());
    }

    @Test
    void testGetCategoryBreakdown_NoExpenses() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(null);

        // When
        List<CategoryBreakdown> result = analyticsService.getCategoryBreakdown(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetCategoryBreakdown_CategoryNotFound() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(180.0);
        when(expenseRepository.sumAmountByUserIdAndCategoryId(1L, 1L)).thenReturn(180.0);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            analyticsService.getCategoryBreakdown(1L);
        });
        assertEquals("Category not found with id: 1", exception.getMessage());
    }

    @Test
    void testGetMonthlyTrends_Success() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(80.0);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 4, 2024)).thenReturn(100.0);

        // When
        List<MonthlyTrend> result = analyticsService.getMonthlyTrends(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(80.0, result.get(0).getTotalAmount());
        assertEquals(100.0, result.get(1).getTotalAmount());
    }

    @Test
    void testGetMonthlyTrends_NoExpenses() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndMonthAndYear(1L, 4, 2024)).thenReturn(null);

        // When
        List<MonthlyTrend> result = analyticsService.getMonthlyTrends(1L, 2024);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetYearlyComparison_Success() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2024)).thenReturn(180.0);
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2023)).thenReturn(150.0);

        // When
        YearlyComparison result = analyticsService.getYearlyComparison(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(180.0, result.getCurrentYearTotal());
        assertEquals(150.0, result.getPreviousYearTotal());
        assertEquals(30.0, result.getChange());
        assertEquals(20.0, result.getChangePercentage());
    }

    @Test
    void testGetYearlyComparison_NoCurrentYearData() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2024)).thenReturn(null);
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2023)).thenReturn(150.0);

        // When
        YearlyComparison result = analyticsService.getYearlyComparison(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(0.0, result.getCurrentYearTotal());
        assertEquals(150.0, result.getPreviousYearTotal());
        assertEquals(-150.0, result.getChange());
        assertEquals(-100.0, result.getChangePercentage());
    }

    @Test
    void testGetYearlyComparison_NoPreviousYearData() {
        // Given
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2024)).thenReturn(180.0);
        when(expenseRepository.sumAmountByUserIdAndYear(1L, 2023)).thenReturn(null);

        // When
        YearlyComparison result = analyticsService.getYearlyComparison(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(180.0, result.getCurrentYearTotal());
        assertEquals(0.0, result.getPreviousYearTotal());
        assertEquals(180.0, result.getChange());
        assertEquals(100.0, result.getChangePercentage());
    }

    @Test
    void testGetExpensesByDateRange_Success() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        List<Expense> expenses = Arrays.asList(expense1, expense2, expense3);
        
        when(expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(
            1L, startDate, endDate, any())).thenReturn(expenses);

        // When
        List<Expense> result = analyticsService.getExpensesByDateRange(1L, startDate, endDate, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(50.0, result.get(0).getAmount());
        assertEquals(30.0, result.get(1).getAmount());
        assertEquals(100.0, result.get(2).getAmount());
    }

    @Test
    void testGetExpensesByDateRange_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        
        when(expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(
            1L, startDate, endDate, any())).thenReturn(Arrays.asList());

        // When
        List<Expense> result = analyticsService.getExpensesByDateRange(1L, startDate, endDate, 0, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetExpensesByCategoryAndDateRange_Success() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        List<Expense> expenses = Arrays.asList(expense1, expense2, expense3);
        
        when(expenseRepository.findByUserIdAndCategoryIdAndDateBetweenOrderByDateDesc(
            1L, 1L, startDate, endDate, any())).thenReturn(expenses);

        // When
        List<Expense> result = analyticsService.getExpensesByCategoryAndDateRange(
            1L, 1L, startDate, endDate, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(50.0, result.get(0).getAmount());
        assertEquals(30.0, result.get(1).getAmount());
        assertEquals(100.0, result.get(2).getAmount());
    }

    @Test
    void testGetExpensesByCategoryAndDateRange_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        
        when(expenseRepository.findByUserIdAndCategoryIdAndDateBetweenOrderByDateDesc(
            1L, 1L, startDate, endDate, any())).thenReturn(Arrays.asList());

        // When
        List<Expense> result = analyticsService.getExpensesByCategoryAndDateRange(
            1L, 1L, startDate, endDate, 0, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetTotalExpensesByDateRange() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        when(expenseRepository.sumAmountByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(180.0);

        // When
        Double result = analyticsService.getTotalExpensesByDateRange(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(180.0, result);
    }

    @Test
    void testGetTotalExpensesByDateRange_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        when(expenseRepository.sumAmountByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(null);

        // When
        Double result = analyticsService.getTotalExpensesByDateRange(1L, startDate, endDate);

        // Then
        assertEquals(0.0, result);
    }

    @Test
    void testGetTotalExpensesByCategoryAndDateRange() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        when(expenseRepository.sumAmountByUserIdAndCategoryIdAndDateBetween(
            1L, 1L, startDate, endDate)).thenReturn(180.0);

        // When
        Double result = analyticsService.getTotalExpensesByCategoryAndDateRange(
            1L, 1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(180.0, result);
    }

    @Test
    void testGetTotalExpensesByCategoryAndDateRange_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        when(expenseRepository.sumAmountByUserIdAndCategoryIdAndDateBetween(
            1L, 1L, startDate, endDate)).thenReturn(null);

        // When
        Double result = analyticsService.getTotalExpensesByCategoryAndDateRange(
            1L, 1L, startDate, endDate);

        // Then
        assertEquals(0.0, result);
    }

    @Test
    void testGetAverageDailyExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 3, 31);
        when(expenseRepository.sumAmountByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(80.0);
        when(expenseRepository.countByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(2L);

        // When
        Double result = analyticsService.getAverageDailyExpenses(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(40.0, result);
    }

    @Test
    void testGetAverageDailyExpenses_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        when(expenseRepository.sumAmountByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(null);
        when(expenseRepository.countByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(0L);

        // When
        Double result = analyticsService.getAverageDailyExpenses(1L, startDate, endDate);

        // Then
        assertEquals(0.0, result);
    }

    @Test
    void testGetExpenseCountByDateRange() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 3, 1);
        LocalDate endDate = LocalDate.of(2024, 4, 30);
        when(expenseRepository.countByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(3L);

        // When
        Long result = analyticsService.getExpenseCountByDateRange(1L, startDate, endDate);

        // Then
        assertNotNull(result);
        assertEquals(3L, result);
    }

    @Test
    void testGetExpenseCountByDateRange_NoExpenses() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);
        when(expenseRepository.countByUserIdAndDateBetween(1L, startDate, endDate)).thenReturn(0L);

        // When
        Long result = analyticsService.getExpenseCountByDateRange(1L, startDate, endDate);

        // Then
        assertEquals(0L, result);
    }
}