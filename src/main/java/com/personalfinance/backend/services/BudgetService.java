package com.personalfinance.backend.services;

import com.personalfinance.backend.dto.BudgetDto;
import com.personalfinance.backend.entities.Budget;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Budget Service Interface
 * 
 * Defines business logic operations for budget management including
 * CRUD operations, period-based queries, category filtering, and budget validation.
 */
public interface BudgetService {
    
    /**
     * Create a new budget
     * 
     * @param userId the user ID
     * @param budgetDto budget details
     * @return created budget DTO
     */
    BudgetDto createBudget(Long userId, BudgetDto budgetDto);
    
    /**
     * Get budget by ID
     * 
     * @param userId the user ID
     * @param budgetId the budget ID
     * @return budget DTO
     */
    BudgetDto getBudgetById(Long userId, Long budgetId);
    
    /**
     * Get all budgets for a user with pagination
     * 
     * @param userId the user ID
     * @param pageable pagination information
     * @return paginated list of budgets
     */
    Page<BudgetDto> getBudgetsByUser(Long userId, Pageable pageable);
    
    /**
     * Get budgets by user and category with pagination
     * 
     * @param userId the user ID
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return paginated list of budgets
     */
    Page<BudgetDto> getBudgetsByUserAndCategory(Long userId, Long categoryId, Pageable pageable);
    
    /**
     * Get budgets by user and period with pagination
     * 
     * @param userId the user ID
     * @param period the budget period
     * @param pageable pagination information
     * @return paginated list of budgets
     */
    Page<BudgetDto> getBudgetsByUserAndPeriod(Long userId, BudgetDto.BudgetPeriod period, Pageable pageable);
    
    /**
     * Get budgets by user within date range with pagination
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of budgets
     */
    Page<BudgetDto> getBudgetsByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * Get active budgets for a user (budgets that include today's date)
     * 
     * @param userId the user ID
     * @param pageable pagination information
     * @return paginated list of active budgets
     */
    Page<BudgetDto> getActiveBudgetsByUser(Long userId, Pageable pageable);
    
    /**
     * Get budget by user, category, and period that includes a specific date
     * 
     * @param userId the user ID
     * @param categoryId the category ID
     * @param period the budget period
     * @param date the date to check
     * @return budget DTO if found
     */
    BudgetDto getBudgetByUserCategoryPeriodAndDate(Long userId, Long categoryId, 
                                                   BudgetDto.BudgetPeriod period, LocalDate date);
    
    /**
     * Update a budget
     * 
     * @param userId the user ID
     * @param budgetId the budget ID
     * @param budgetDto updated budget details
     * @return updated budget DTO
     */
    BudgetDto updateBudget(Long userId, Long budgetId, BudgetDto budgetDto);
    
    /**
     * Delete a budget
     * 
     * @param userId the user ID
     * @param budgetId the budget ID
     */
    void deleteBudget(Long userId, Long budgetId);
    
    /**
     * Calculate total budgeted amount for user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total budgeted amount
     */
    BigDecimal calculateTotalBudgetedAmount(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Calculate remaining budget for a specific budget
     * 
     * @param userId the user ID
     * @param budgetId the budget ID
     * @return remaining budget amount
     */
    BigDecimal calculateRemainingBudget(Long userId, Long budgetId);
    
    /**
     * Check if budget is exceeded for a specific budget
     * 
     * @param userId the user ID
     * @param budgetId the budget ID
     * @return true if budget is exceeded
     */
    boolean isBudgetExceeded(Long userId, Long budgetId);
    
    /**
     * Get budgets by user for a specific year
     * 
     * @param userId the user ID
     * @param year the year
     * @param pageable pagination information
     * @return paginated list of budgets
     */
    Page<BudgetDto> getBudgetsByUserAndYear(Long userId, int year, Pageable pageable);
    
    /**
     * Get budgets by user for a specific month and year
     * 
     * @param userId the user ID
     * @param year the year
     * @param month the month (1-12)
     * @param pageable pagination information
     * @return paginated list of budgets
     */
    Page<BudgetDto> getBudgetsByUserAndMonth(Long userId, int year, int month, Pageable pageable);
    
    /**
     * Convert Budget entity to BudgetDto
     * 
     * @param budget the budget entity
     * @return budget DTO
     */
    BudgetDto convertToDto(Budget budget);
    
    /**
     * Convert BudgetDto to Budget entity
     * 
     * @param budgetDto the budget DTO
     * @param user the user entity
     * @param category the category entity
     * @return budget entity
     */
    Budget convertToEntity(BudgetDto budgetDto, User user, Category category);
}