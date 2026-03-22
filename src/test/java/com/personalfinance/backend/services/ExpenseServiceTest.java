package com.personalfinance.backend.services;

import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.services.impl.ExpenseServiceImpl;
import com.personalfinance.backend.dto.ExpenseDto;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.exceptions.ValidationException;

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
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private User testUser;
    private Category testCategory;
    private Expense testExpense;
    private ExpenseDto expenseDto;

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

        testExpense = new Expense();
        testExpense.setId(1L);
        testExpense.setAmount(50.0);
        testExpense.setDescription("Lunch");
        testExpense.setDate(LocalDate.now());
        testExpense.setUser(testUser);
        testExpense.setCategory(testCategory);

        expenseDto = new ExpenseDto();
        expenseDto.setAmount(75.0);
        expenseDto.setDescription("Dinner");
        expenseDto.setDate(LocalDate.now());
        expenseDto.setCategoryId(1L);
    }

    @Test
    void testCreateExpense_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseDto result = expenseService.createExpense(1L, expenseDto);

        // Then
        assertNotNull(result);
        assertEquals(75.0, result.getAmount());
        assertEquals("Dinner", result.getDescription());
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }

    @Test
    void testCreateExpense_CategoryNotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.createExpense(1L, expenseDto);
        });
        assertEquals("Category not found with id: 1", exception.getMessage());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void testCreateExpense_NegativeAmount() {
        // Given
        expenseDto.setAmount(-50.0);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            expenseService.createExpense(1L, expenseDto);
        });
        assertEquals("Expense amount must be positive", exception.getMessage());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void testCreateExpense_EmptyDescription() {
        // Given
        expenseDto.setDescription("");

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            expenseService.createExpense(1L, expenseDto);
        });
        assertEquals("Expense description cannot be empty", exception.getMessage());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void testGetExpenseById_Success() {
        // Given
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(testExpense));

        // When
        ExpenseDto result = expenseService.getExpenseById(1L);

        // Then
        assertNotNull(result);
        assertEquals(50.0, result.getAmount());
        assertEquals("Lunch", result.getDescription());
        assertEquals(1L, result.getCategoryId());
    }

    @Test
    void testGetExpenseById_NotFound() {
        // Given
        when(expenseRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.getExpenseById(1L);
        });
        assertEquals("Expense not found with id: 1", exception.getMessage());
    }

    @Test
    void testUpdateExpense_Success() {
        // Given
        ExpenseDto updateDto = new ExpenseDto();
        updateDto.setAmount(100.0);
        updateDto.setDescription("Updated lunch");
        updateDto.setCategoryId(1L);

        when(expenseRepository.findById(1L)).thenReturn(Optional.of(testExpense));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(expenseRepository.save(any(Expense.class))).thenReturn(testExpense);

        // When
        ExpenseDto result = expenseService.updateExpense(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals(100.0, result.getAmount());
        assertEquals("Updated lunch", result.getDescription());
        verify(expenseRepository, times(1)).save(any(Expense.class));
    }

    @Test
    void testUpdateExpense_ExpenseNotFound() {
        // Given
        ExpenseDto updateDto = new ExpenseDto();
        updateDto.setAmount(100.0);

        when(expenseRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.updateExpense(1L, updateDto);
        });
        assertEquals("Expense not found with id: 1", exception.getMessage());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void testUpdateExpense_CategoryNotFound() {
        // Given
        ExpenseDto updateDto = new ExpenseDto();
        updateDto.setAmount(100.0);
        updateDto.setCategoryId(999L);

        when(expenseRepository.findById(1L)).thenReturn(Optional.of(testExpense));
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.updateExpense(1L, updateDto);
        });
        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void testDeleteExpense_Success() {
        // Given
        when(expenseRepository.existsById(1L)).thenReturn(true);
        doNothing().when(expenseRepository).deleteById(1L);

        // When
        assertDoesNotThrow(() -> expenseService.deleteExpense(1L));

        // Then
        verify(expenseRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteExpense_NotFound() {
        // Given
        when(expenseRepository.existsById(1L)).thenReturn(false);

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            expenseService.deleteExpense(1L);
        });
        assertEquals("Expense not found with id: 1", exception.getMessage());
        verify(expenseRepository, never()).deleteById(anyLong());
    }

    @Test
    void testGetExpensesByUserId_Success() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseRepository.findByUserIdOrderByDateDesc(1L, any())).thenReturn(expenses);

        // When
        List<ExpenseDto> result = expenseService.getExpensesByUserId(1L, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(50.0, result.get(0).getAmount());
        assertEquals("Lunch", result.get(0).getDescription());
    }

    @Test
    void testGetExpensesByUserId_WithCategoryFilter() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseRepository.findByUserIdAndCategoryIdOrderByDateDesc(1L, 1L, any())).thenReturn(expenses);

        // When
        List<ExpenseDto> result = expenseService.getExpensesByUserId(1L, 1L, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(50.0, result.get(0).getAmount());
    }

    @Test
    void testGetExpensesByUserId_WithDateRange() {
        // Given
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        List<Expense> expenses = Arrays.asList(testExpense);
        
        when(expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(
            1L, startDate, endDate, any())).thenReturn(expenses);

        // When
        List<ExpenseDto> result = expenseService.getExpensesByUserId(1L, startDate, endDate, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(50.0, result.get(0).getAmount());
    }

    @Test
    void testGetExpensesByUserId_WithCategoryAndDateRange() {
        // Given
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        List<Expense> expenses = Arrays.asList(testExpense);
        
        when(expenseRepository.findByUserIdAndCategoryIdAndDateBetweenOrderByDateDesc(
            1L, 1L, startDate, endDate, any())).thenReturn(expenses);

        // When
        List<ExpenseDto> result = expenseService.getExpensesByUserId(1L, 1L, startDate, endDate, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(50.0, result.get(0).getAmount());
    }

    @Test
    void testGetTotalExpensesByUserId() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(500.0);

        // When
        Double result = expenseService.getTotalExpensesByUserId(1L);

        // Then
        assertNotNull(result);
        assertEquals(500.0, result);
    }

    @Test
    void testGetTotalExpensesByUserId_NoExpenses() {
        // Given
        when(expenseRepository.sumAmountByUserId(1L)).thenReturn(null);

        // When
        Double result = expenseService.getTotalExpensesByUserId(1L);

        // Then
        assertEquals(0.0, result);
    }

    @Test
    void testGetExpensesByCategoryId() {
        // Given
        List<Expense> expenses = Arrays.asList(testExpense);
        when(expenseRepository.findByCategoryId(1L)).thenReturn(expenses);

        // When
        List<ExpenseDto> result = expenseService.getExpensesByCategoryId(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(50.0, result.get(0).getAmount());
    }

    @Test
    void testGetExpensesByCategoryId_NoExpenses() {
        // Given
        when(expenseRepository.findByCategoryId(1L)).thenReturn(Arrays.asList());

        // When
        List<ExpenseDto> result = expenseService.getExpensesByCategoryId(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}