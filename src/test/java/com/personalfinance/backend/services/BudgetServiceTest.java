package com.personalfinance.backend.services;

import com.personalfinance.backend.entities.Budget;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.repositories.BudgetRepository;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.services.impl.BudgetServiceImpl;
import com.personalfinance.backend.dto.BudgetDto;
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
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BudgetServiceImpl budgetService;

    private User testUser;
    private Category testCategory;
    private Budget testBudget;
    private BudgetDto budgetDto;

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

        testBudget = new Budget();
        testBudget.setId(1L);
        testBudget.setAmount(500.0);
        testBudget.setMonth(3);
        testBudget.setYear(2024);
        testBudget.setUser(testUser);
        testBudget.setCategory(testCategory);

        budgetDto = new BudgetDto();
        budgetDto.setAmount(600.0);
        budgetDto.setMonth(4);
        budgetDto.setYear(2024);
        budgetDto.setCategoryId(1L);
    }

    @Test
    void testCreateBudget_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
            1L, 1L, 4, 2024)).thenReturn(Optional.empty());
        when(budgetRepository.save(any(Budget.class))).thenReturn(testBudget);

        // When
        BudgetDto result = budgetService.createBudget(1L, budgetDto);

        // Then
        assertNotNull(result);
        assertEquals(600.0, result.getAmount());
        assertEquals(4, result.getMonth());
        assertEquals(2024, result.getYear());
        verify(budgetRepository, times(1)).save(any(Budget.class));
    }

    @Test
    void testCreateBudget_CategoryNotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            budgetService.createBudget(1L, budgetDto);
        });
        assertEquals("Category not found with id: 1", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testCreateBudget_BudgetAlreadyExists() {
        // Given
        Budget existingBudget = new Budget();
        existingBudget.setId(2L);
        existingBudget.setAmount(400.0);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
            1L, 1L, 4, 2024)).thenReturn(Optional.of(existingBudget));

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            budgetService.createBudget(1L, budgetDto);
        });
        assertEquals("Budget already exists for this category and month", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testCreateBudget_NegativeAmount() {
        // Given
        budgetDto.setAmount(-100.0);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            budgetService.createBudget(1L, budgetDto);
        });
        assertEquals("Budget amount must be positive", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testCreateBudget_InvalidMonth() {
        // Given
        budgetDto.setMonth(13);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            budgetService.createBudget(1L, budgetDto);
        });
        assertEquals("Month must be between 1 and 12", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testCreateBudget_InvalidYear() {
        // Given
        budgetDto.setYear(1999);

        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            budgetService.createBudget(1L, budgetDto);
        });
        assertEquals("Year must be 2000 or later", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testGetBudgetById_Success() {
        // Given
        when(budgetRepository.findById(1L)).thenReturn(Optional.of(testBudget));

        // When
        BudgetDto result = budgetService.getBudgetById(1L);

        // Then
        assertNotNull(result);
        assertEquals(500.0, result.getAmount());
        assertEquals(3, result.getMonth());
        assertEquals(2024, result.getYear());
        assertEquals(1L, result.getCategoryId());
    }

    @Test
    void testGetBudgetById_NotFound() {
        // Given
        when(budgetRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            budgetService.getBudgetById(1L);
        });
        assertEquals("Budget not found with id: 1", exception.getMessage());
    }

    @Test
    void testUpdateBudget_Success() {
        // Given
        BudgetDto updateDto = new BudgetDto();
        updateDto.setAmount(700.0);
        updateDto.setMonth(3);
        updateDto.setYear(2024);
        updateDto.setCategoryId(1L);

        when(budgetRepository.findById(1L)).thenReturn(Optional.of(testBudget));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(budgetRepository.save(any(Budget.class))).thenReturn(testBudget);

        // When
        BudgetDto result = budgetService.updateBudget(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals(700.0, result.getAmount());
        assertEquals(3, result.getMonth());
        assertEquals(2024, result.getYear());
        verify(budgetRepository, times(1)).save(any(Budget.class));
    }

    @Test
    void testUpdateBudget_BudgetNotFound() {
        // Given
        BudgetDto updateDto = new BudgetDto();
        updateDto.setAmount(700.0);

        when(budgetRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            budgetService.updateBudget(1L, updateDto);
        });
        assertEquals("Budget not found with id: 1", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testUpdateBudget_CategoryNotFound() {
        // Given
        BudgetDto updateDto = new BudgetDto();
        updateDto.setAmount(700.0);
        updateDto.setCategoryId(999L);

        when(budgetRepository.findById(1L)).thenReturn(Optional.of(testBudget));
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            budgetService.updateBudget(1L, updateDto);
        });
        assertEquals("Category not found with id: 999", exception.getMessage());
        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void testDeleteBudget_Success() {
        // Given
        when(budgetRepository.existsById(1L)).thenReturn(true);
        doNothing().when(budgetRepository).deleteById(1L);

        // When
        assertDoesNotThrow(() -> budgetService.deleteBudget(1L));

        // Then
        verify(budgetRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteBudget_NotFound() {
        // Given
        when(budgetRepository.existsById(1L)).thenReturn(false);

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            budgetService.deleteBudget(1L);
        });
        assertEquals("Budget not found with id: 1", exception.getMessage());
        verify(budgetRepository, never()).deleteById(anyLong());
    }

    @Test
    void testGetBudgetsByUserId_Success() {
        // Given
        List<Budget> budgets = Arrays.asList(testBudget);
        when(budgetRepository.findByUserIdOrderByYearDescMonthDesc(1L)).thenReturn(budgets);

        // When
        List<BudgetDto> result = budgetService.getBudgetsByUserId(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(500.0, result.get(0).getAmount());
        assertEquals(3, result.get(0).getMonth());
        assertEquals(2024, result.get(0).getYear());
    }

    @Test
    void testGetBudgetsByUserId_NoBudgets() {
        // Given
        when(budgetRepository.findByUserIdOrderByYearDescMonthDesc(1L)).thenReturn(Arrays.asList());

        // When
        List<BudgetDto> result = budgetService.getBudgetsByUserId(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetBudgetsByUserIdAndMonth_Success() {
        // Given
        List<Budget> budgets = Arrays.asList(testBudget);
        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(budgets);

        // When
        List<BudgetDto> result = budgetService.getBudgetsByUserIdAndMonth(1L, 3, 2024);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(500.0, result.get(0).getAmount());
    }

    @Test
    void testGetBudgetsByUserIdAndMonth_NoBudgets() {
        // Given
        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(Arrays.asList());

        // When
        List<BudgetDto> result = budgetService.getBudgetsByUserIdAndMonth(1L, 3, 2024);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetBudgetByUserIdAndCategoryAndMonth_Success() {
        // Given
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
            1L, 1L, 3, 2024)).thenReturn(Optional.of(testBudget));

        // When
        BudgetDto result = budgetService.getBudgetByUserIdAndCategoryAndMonth(1L, 1L, 3, 2024);

        // Then
        assertNotNull(result);
        assertEquals(500.0, result.getAmount());
        assertEquals(3, result.getMonth());
        assertEquals(2024, result.getYear());
    }

    @Test
    void testGetBudgetByUserIdAndCategoryAndMonth_NotFound() {
        // Given
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
            1L, 1L, 3, 2024)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            budgetService.getBudgetByUserIdAndCategoryAndMonth(1L, 1L, 3, 2024);
        });
        assertEquals("Budget not found for user 1, category 1, month 3, year 2024", exception.getMessage());
    }

    @Test
    void testGetTotalBudgetByUserIdAndMonth() {
        // Given
        when(budgetRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(1500.0);

        // When
        Double result = budgetService.getTotalBudgetByUserIdAndMonth(1L, 3, 2024);

        // Then
        assertNotNull(result);
        assertEquals(1500.0, result);
    }

    @Test
    void testGetTotalBudgetByUserIdAndMonth_NoBudgets() {
        // Given
        when(budgetRepository.sumAmountByUserIdAndMonthAndYear(1L, 3, 2024)).thenReturn(null);

        // When
        Double result = budgetService.getTotalBudgetByUserIdAndMonth(1L, 3, 2024);

        // Then
        assertEquals(0.0, result);
    }

    @Test
    void testGetBudgetsByCategoryId() {
        // Given
        List<Budget> budgets = Arrays.asList(testBudget);
        when(budgetRepository.findByCategoryId(1L)).thenReturn(budgets);

        // When
        List<BudgetDto> result = budgetService.getBudgetsByCategoryId(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(500.0, result.get(0).getAmount());
    }

    @Test
    void testGetBudgetsByCategoryId_NoBudgets() {
        // Given
        when(budgetRepository.findByCategoryId(1L)).thenReturn(Arrays.asList());

        // When
        List<BudgetDto> result = budgetService.getBudgetsByCategoryId(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetBudgetsByUserIdAndYear() {
        // Given
        List<Budget> budgets = Arrays.asList(testBudget);
        when(budgetRepository.findByUserIdAndYearOrderByMonthDesc(1L, 2024)).thenReturn(budgets);

        // When
        List<BudgetDto> result = budgetService.getBudgetsByUserIdAndYear(1L, 2024);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(500.0, result.get(0).getAmount());
        assertEquals(2024, result.get(0).getYear());
    }
}