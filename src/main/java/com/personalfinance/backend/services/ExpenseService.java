package com.personalfinance.backend.services;

import com.personalfinance.backend.dto.ExpenseDto;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Expense Service Interface
 * 
 * Defines business logic operations for expense management including
 * CRUD operations, date-based queries, category filtering, and aggregation.
 */
public interface ExpenseService {
    
    /**
     * Create a new expense
     * 
     * @param userId the user ID
     * @param expenseDto expense details
     * @return created expense DTO
     */
    ExpenseDto createExpense(Long userId, ExpenseDto expenseDto);
    
    /**
     * Get expense by ID
     * 
     * @param userId the user ID
     * @param expenseId the expense ID
     * @return expense DTO
     */
    ExpenseDto getExpenseById(Long userId, Long expenseId);
    
    /**
     * Get all expenses for a user with pagination
     * 
     * @param userId the user ID
     * @param pageable pagination information
     * @return paginated list of expenses
     */
    Page<ExpenseDto> getExpensesByUser(Long userId, Pageable pageable);
    
    /**
     * Get expenses by user and category with pagination
     * 
     * @param userId the user ID
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return paginated list of expenses
     */
    Page<ExpenseDto> getExpensesByUserAndCategory(Long userId, Long categoryId, Pageable pageable);
    
    /**
     * Get expenses by user within date range with pagination
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of expenses
     */
    Page<ExpenseDto> getExpensesByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * Get expenses by user, category, and date range with pagination
     * 
     * @param userId the user ID
     * @param categoryId the category ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of expenses
     */
    Page<ExpenseDto> getExpensesByUserCategoryAndDateRange(Long userId, Long categoryId, 
                                                           LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * Update an expense
     * 
     * @param userId the user ID
     * @param expenseId the expense ID
     * @param expenseDto updated expense details
     * @return updated expense DTO
     */
    ExpenseDto updateExpense(Long userId, Long expenseId, ExpenseDto expenseDto);
    
    /**
     * Delete an expense
     * 
     * @param userId the user ID
     * @param expenseId the expense ID
     */
    void deleteExpense(Long userId, Long expenseId);
    
    /**
     * Get recurring expenses for a user
     * 
     * @param userId the user ID
     * @return list of recurring expenses
     */
    List<ExpenseDto> getRecurringExpenses(Long userId);
    
    /**
     * Calculate total expenses for user within date range
     * 
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total amount of expenses
     */
    BigDecimal calculateTotalExpenses(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Calculate total expenses by category for user within date range
     * 
     * @param userId the user ID
     * @param categoryId the category ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total amount of expenses for the category
     */
    BigDecimal calculateTotalExpensesByCategory(Long userId, Long categoryId, 
                                               LocalDate startDate, LocalDate endDate);
    
    /**
     * Get expenses by user for a specific month and year
     * 
     * @param userId the user ID
     * @param year the year
     * @param month the month (1-12)
     * @param pageable pagination information
     * @return paginated list of expenses
     */
    Page<ExpenseDto> getExpensesByUserAndMonth(Long userId, int year, int month, Pageable pageable);
    
    /**
     * Get expenses by user for a specific year
     * 
     * @param userId the user ID
     * @param year the year
     * @param pageable pagination information
     * @return paginated list of expenses
     */
    Page<ExpenseDto> getExpensesByUserAndYear(Long userId, int year, Pageable pageable);
    
    /**
     * Convert Expense entity to ExpenseDto
     * 
     * @param expense the expense entity
     * @return expense DTO
     */
    ExpenseDto convertToDto(Expense expense);
    
    /**
     * Convert ExpenseDto to Expense entity
     * 
     * @param expenseDto the expense DTO
     * @param user the user entity
     * @param category the category entity
     * @return expense entity
     */
    Expense convertToEntity(ExpenseDto expenseDto, User user, Category category);
}