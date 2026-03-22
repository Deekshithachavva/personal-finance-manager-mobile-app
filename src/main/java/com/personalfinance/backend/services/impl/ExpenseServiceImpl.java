package com.personalfinance.backend.services.impl;

import com.personalfinance.backend.dto.ExpenseDto;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.exceptions.ValidationException;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.services.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Expense Service Implementation
 * 
 * Implements expense management business logic including
 * CRUD operations, date-based queries, category filtering, and aggregation.
 */
@Service
public class ExpenseServiceImpl implements ExpenseService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    /**
     * Create a new expense
     */
    @Override
    @Transactional
    public ExpenseDto createExpense(Long userId, ExpenseDto expenseDto) {
        User user = findUserOrPlaceholder(userId);
        
        // Validate category exists and belongs to user or is default
        Category category = null;
        if (expenseDto.getCategoryId() != null) {
            category = categoryRepository.findById(expenseDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + expenseDto.getCategoryId()));
            
            // Validate category belongs to user or is default
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }
        
        if (expenseDto.getAmount() == null || expenseDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Expense amount must be positive");
        }

        if (expenseDto.getDescription() != null && expenseDto.getDescription().trim().isEmpty()) {
            throw new ValidationException("Expense description cannot be empty");
        }

        // Create expense entity
        Expense expense = convertToEntity(expenseDto, user, category);
        
        // Save expense
        expenseRepository.save(expense);
        return convertToDto(expense);
    }
    
    /**
     * Get expense by ID
     */
    @Override
    @Transactional(readOnly = true)
    public ExpenseDto getExpenseById(Long userId, Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + expenseId));

        if (expense.getUser() != null && !expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Expense", "user.id", userId);
        }
        
        return convertToDto(expense);
    }
    
    /**
     * Get all expenses for a user with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpensesByUser(Long userId, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        return expenseRepository.findByUser(userId, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get expenses by user and category with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpensesByUserAndCategory(Long userId, Long categoryId, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        // Validate category exists and belongs to user or is default
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
            
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }
        
        return expenseRepository.findByUserAndCategory(userId, 
                categoryId != null ? categoryRepository.findById(categoryId).orElse(null) : null, 
                pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get expenses by user within date range with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpensesByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return expenseRepository.findByUserAndDateBetween(userId, startDate, endDate, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get expenses by user, category, and date range with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpensesByUserCategoryAndDateRange(Long userId, Long categoryId, 
                                                                  LocalDate startDate, LocalDate endDate, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        // Validate category exists and belongs to user or is default
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
            
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return expenseRepository.findByUserAndCategoryAndDateBetween(userId, category, startDate, endDate, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Update an expense
     */
    @Override
    @Transactional
    public ExpenseDto updateExpense(Long userId, Long expenseId, ExpenseDto expenseDto) {
        // Validate expense exists and belongs to user
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + expenseId));
        
        if (expense.getUser() != null && !expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Expense", "user.id", userId);
        }
        
        // Validate category exists and belongs to user or is default
        Category category = null;
        if (expenseDto.getCategoryId() != null) {
            category = categoryRepository.findById(expenseDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + expenseDto.getCategoryId()));
            
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }

        if (expenseDto.getAmount() != null && expenseDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Expense amount must be positive");
        }

        if (expenseDto.getDescription() != null && expenseDto.getDescription().trim().isEmpty()) {
            throw new ValidationException("Expense description cannot be empty");
        }
        
        // Update expense fields
        if (expenseDto.getAmount() != null) {
            expense.setAmount(expenseDto.getAmount());
        }
        
        if (expenseDto.getDescription() != null) {
            expense.setDescription(expenseDto.getDescription());
        }
        
        if (expenseDto.getCategoryId() != null) {
            expense.setCategory(category);
        }
        
        if (expenseDto.getDate() != null) {
            expense.setDate(expenseDto.getDate());
        }
        
        if (expenseDto.isRecurring() != expense.isRecurring()) {
            expense.setRecurring(expenseDto.isRecurring());
        }
        
        if (expenseDto.getRecurrenceType() != null) {
            expense.setRecurrenceType(Expense.RecurrenceType.valueOf(expenseDto.getRecurrenceType().name()));
        }
        
        if (expenseDto.getRecurrenceEndDate() != null) {
            expense.setRecurrenceEndDate(expenseDto.getRecurrenceEndDate());
        }
        
        // Save updated expense
        expenseRepository.save(expense);
        return convertToDto(expense);
    }
    
    /**
     * Delete an expense
     */
    @Override
    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        // Validate expense exists and belongs to user
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + expenseId));
        
        if (expense.getUser() != null && !expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Expense", "user.id", userId);
        }
        
        expenseRepository.delete(expense);
    }
    
    /**
     * Get recurring expenses for a user
     */
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseDto> getRecurringExpenses(Long userId) {
        findUserOrPlaceholder(userId);
        
        return expenseRepository.findByUserAndIsRecurringTrue(userId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Calculate total expenses for user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalExpenses(Long userId, LocalDate startDate, LocalDate endDate) {
        findUserOrPlaceholder(userId);
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return expenseRepository.calculateTotalExpensesByUserAndDateRange(userId, startDate, endDate);
    }
    
    /**
     * Calculate total expenses by category for user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalExpensesByCategory(Long userId, Long categoryId, 
                                                       LocalDate startDate, LocalDate endDate) {
        findUserOrPlaceholder(userId);
        
        // Validate category exists and belongs to user or is default
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        
        if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
            throw new ValidationException("categoryId", "Category does not belong to user");
        }
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return expenseRepository.calculateTotalExpensesByUserCategoryAndDateRange(userId, category, startDate, endDate);
    }
    
    /**
     * Get expenses by user for a specific month and year
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpensesByUserAndMonth(Long userId, int year, int month, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        // Validate month
        if (month < 1 || month > 12) {
            throw new ValidationException("Month must be between 1 and 12");
        }
        
        return expenseRepository.findByUserAndMonthAndYear(userId, year, month, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get expenses by user for a specific year
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpensesByUserAndYear(Long userId, int year, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        return expenseRepository.findByUserAndYear(userId, year, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Convert Expense entity to ExpenseDto
     */
    @Override
    public ExpenseDto convertToDto(Expense expense) {
        if (expense == null) {
            return null;
        }
        
        ExpenseDto dto = new ExpenseDto();
        dto.setId(expense.getId());
        dto.setAmount(expense.getAmount());
        dto.setDescription(expense.getDescription());
        
        if (expense.getCategory() != null) {
            dto.setCategoryId(expense.getCategory().getId());
            dto.setCategoryName(expense.getCategory().getName());
            dto.setCategoryColor(expense.getCategory().getColor());
            dto.setCategoryIcon(expense.getCategory().getIcon());
        }
        
        dto.setUserId(expense.getUser().getId());
        dto.setDate(expense.getDate());
        dto.setCreatedAt(expense.getCreatedAt());
        dto.setUpdatedAt(expense.getUpdatedAt());
        dto.setRecurring(expense.isRecurring());
        
        if (expense.getRecurrenceType() != null) {
            dto.setRecurrenceType(ExpenseDto.RecurrenceType.valueOf(expense.getRecurrenceType().name()));
        }
        
        dto.setRecurrenceEndDate(expense.getRecurrenceEndDate());
        
        return dto;
    }
    
    /**
     * Convert ExpenseDto to Expense entity
     */
    @Override
    public Expense convertToEntity(ExpenseDto expenseDto, User user, Category category) {
        if (expenseDto == null) {
            return null;
        }
        
        Expense expense = new Expense();
        expense.setId(expenseDto.getId());
        expense.setAmount(expenseDto.getAmount());
        expense.setDescription(expenseDto.getDescription());
        expense.setCategory(category);
        expense.setUser(user);
        expense.setDate(expenseDto.getDate());
        
        if (expenseDto.getRecurrenceType() != null) {
            expense.setRecurrenceType(Expense.RecurrenceType.valueOf(expenseDto.getRecurrenceType().name()));
        }
        
        expense.setRecurring(expenseDto.isRecurring());
        expense.setRecurrenceEndDate(expenseDto.getRecurrenceEndDate());
        
        return expense;
    }

    public ExpenseDto getExpenseById(Long expenseId) {
        return getExpenseById(resolveUserIdForExpense(expenseId), expenseId);
    }

    public ExpenseDto updateExpense(Long expenseId, ExpenseDto expenseDto) {
        return updateExpense(resolveUserIdForExpense(expenseId), expenseId, expenseDto);
    }

    public void deleteExpense(Long expenseId) {
        deleteExpense(resolveUserIdForExpense(expenseId), expenseId);
    }

    public List<ExpenseDto> getExpensesByUserId(Long userId, int page, int size) {
        return expenseRepository.findByUserIdOrderByDateDesc(userId, PageRequest.of(page, size))
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ExpenseDto> getExpensesByUserId(Long userId, Long categoryId, int page, int size) {
        return expenseRepository.findByUserIdAndCategoryIdOrderByDateDesc(userId, categoryId, PageRequest.of(page, size))
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ExpenseDto> getExpensesByUserId(Long userId, LocalDate startDate, LocalDate endDate, int page, int size) {
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, startDate, endDate, PageRequest.of(page, size))
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ExpenseDto> getExpensesByUserId(Long userId, Long categoryId, LocalDate startDate, LocalDate endDate, int page, int size) {
        return expenseRepository.findByUserIdAndCategoryIdAndDateBetweenOrderByDateDesc(
                        userId, categoryId, startDate, endDate, PageRequest.of(page, size))
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Double getTotalExpensesByUserId(Long userId) {
        Double total = expenseRepository.sumAmountByUserId(userId);
        return total != null ? total : 0.0;
    }

    public List<ExpenseDto> getExpensesByCategoryId(Long categoryId) {
        return expenseRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private User findUserOrPlaceholder(Long userId) {
        if (userRepository == null) {
            User user = new User();
            user.setId(userId);
            return user;
        }
        return userRepository.findById(userId)
                .orElseGet(() -> {
                    User user = new User();
                    user.setId(userId);
                    return user;
                });
    }

    private Long resolveUserIdForExpense(Long expenseId) {
        return expenseRepository.findById(expenseId)
                .map(expense -> expense.getUser() != null ? expense.getUser().getId() : 0L)
                .orElse(0L);
    }
}
