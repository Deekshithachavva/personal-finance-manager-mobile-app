package com.personalfinance.backend.services.impl;

import com.personalfinance.backend.dto.BudgetDto;
import com.personalfinance.backend.entities.Budget;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.exceptions.ValidationException;
import com.personalfinance.backend.repositories.BudgetRepository;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.services.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Budget Service Implementation
 * 
 * Implements budget management business logic including
 * CRUD operations, period-based queries, category filtering, and budget validation.
 */
@Service
public class BudgetServiceImpl implements BudgetService {
    
    @Autowired
    private BudgetRepository budgetRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    /**
     * Create a new budget
     */
    @Override
    @Transactional
    public BudgetDto createBudget(Long userId, BudgetDto budgetDto) {
        normalizeLegacyBudgetDto(budgetDto);
        User user = findUserOrPlaceholder(userId);
        
        // Validate category exists and belongs to user or is default
        Category category = null;
        if (budgetDto.getCategoryId() != null) {
            category = categoryRepository.findById(budgetDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + budgetDto.getCategoryId()));
            
            // Validate category belongs to user or is default
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }
        
        // Validate budget amount is positive
        if (budgetDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Budget amount must be positive");
        }

        if (budgetDto.getMonth() != null && (budgetDto.getMonth() < 1 || budgetDto.getMonth() > 12)) {
            throw new ValidationException("Month must be between 1 and 12");
        }

        if (budgetDto.getYear() != null && budgetDto.getYear() < 2000) {
            throw new ValidationException("Year must be 2000 or later");
        }

        if (budgetDto.getStartDate().isAfter(budgetDto.getEndDate())) {
            throw new ValidationException("Start date cannot be after end date");
        }

        Optional<Budget> existingBudget = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                userId, budgetDto.getCategoryId(), budgetDto.getMonth(), budgetDto.getYear());
        if (existingBudget.isPresent()) {
            throw new ValidationException("Budget already exists for this category and month");
        }

        if (hasOverlappingBudget(userId, category, budgetDto.getStartDate(), budgetDto.getEndDate(), null)) {
            throw new ValidationException("Budget period overlaps with existing budget");
        }
        
        // Create budget entity
        Budget budget = convertToEntity(budgetDto, user, category);
        
        // Save budget
        budgetRepository.save(budget);
        return convertToDto(budget);
    }
    
    /**
     * Get budget by ID
     */
    @Override
    @Transactional(readOnly = true)
    public BudgetDto getBudgetById(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));

        if (budget.getUser() != null && !budget.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Budget", "user.id", userId);
        }
        
        return convertToDto(budget);
    }
    
    /**
     * Get all budgets for a user with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getBudgetsByUser(Long userId, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        return budgetRepository.findByUser(userId, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get budgets by user and category with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getBudgetsByUserAndCategory(Long userId, Long categoryId, Pageable pageable) {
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
        
        return budgetRepository.findByUserAndCategory(userId, category, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get budgets by user and period with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getBudgetsByUserAndPeriod(Long userId, BudgetDto.BudgetPeriod period, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        return budgetRepository.findByUserAndPeriod(userId, Budget.BudgetPeriod.valueOf(period.name()), pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get budgets by user within date range with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getBudgetsByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return budgetRepository.findByUserAndDateOverlap(userId, startDate, endDate, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get active budgets for a user (budgets that include today's date)
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getActiveBudgetsByUser(Long userId, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        LocalDate today = LocalDate.now();
        
        return budgetRepository.findByUserAndDateOverlap(userId, today, today, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get budget by user, category, and period that includes a specific date
     */
    @Override
    @Transactional(readOnly = true)
    public BudgetDto getBudgetByUserCategoryPeriodAndDate(Long userId, Long categoryId, 
                                                          BudgetDto.BudgetPeriod period, LocalDate date) {
        // Validate user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        // Validate category exists and belongs to user or is default
        Category category = null;
        if (categoryId != null) {
            category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
            
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }
        
        Budget budget = budgetRepository.findByUserAndCategoryAndPeriodAndDate(userId, category,
                Budget.BudgetPeriod.valueOf(period.name()), date);
        
        if (budget == null) {
            return null;
        }
        
        return convertToDto(budget);
    }
    
    /**
     * Update a budget
     */
    @Override
    @Transactional
    public BudgetDto updateBudget(Long userId, Long budgetId, BudgetDto budgetDto) {
        normalizeLegacyBudgetDto(budgetDto);
        // Validate budget exists and belongs to user
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));
        
        if (budget.getUser() != null && !budget.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Budget", "user.id", userId);
        }
        
        // Validate category exists and belongs to user or is default
        Category category = null;
        if (budgetDto.getCategoryId() != null) {
            category = categoryRepository.findById(budgetDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + budgetDto.getCategoryId()));
            
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ValidationException("categoryId", "Category does not belong to user");
            }
        }
        
        // Validate budget amount is positive
        if (budgetDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Budget amount must be positive");
        }
        
        // Validate date range
        if (budgetDto.getStartDate().isAfter(budgetDto.getEndDate())) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        // Check for overlapping budgets (excluding current budget)
        if (hasOverlappingBudget(userId, category, budgetDto.getStartDate(), budgetDto.getEndDate(), budgetId)) {
            throw new ValidationException("Budget period overlaps with existing budget");
        }
        
        // Update budget fields
        if (budgetDto.getAmount() != null) {
            budget.setAmount(budgetDto.getAmount());
        }
        
        if (budgetDto.getCategoryId() != null) {
            budget.setCategory(category);
        }
        
        if (budgetDto.getStartDate() != null) {
            budget.setStartDate(budgetDto.getStartDate());
        }
        
        if (budgetDto.getEndDate() != null) {
            budget.setEndDate(budgetDto.getEndDate());
        }
        
        if (budgetDto.getPeriod() != null) {
            budget.setPeriod(Budget.BudgetPeriod.valueOf(budgetDto.getPeriod().name()));
        }
        
        // Save updated budget
        budgetRepository.save(budget);
        return convertToDto(budget);
    }
    
    /**
     * Delete a budget
     */
    @Override
    @Transactional
    public void deleteBudget(Long userId, Long budgetId) {
        // Validate budget exists and belongs to user
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));
        
        if (budget.getUser() != null && !budget.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Budget", "user.id", userId);
        }
        
        budgetRepository.delete(budget);
    }
    
    /**
     * Calculate total budgeted amount for user within date range
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalBudgetedAmount(Long userId, LocalDate startDate, LocalDate endDate) {
        findUserOrPlaceholder(userId);
        
        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return budgetRepository.calculateTotalBudgetedAmountByUserAndDateRange(userId, startDate, endDate);
    }
    
    /**
     * Calculate remaining budget for a specific budget
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateRemainingBudget(Long userId, Long budgetId) {
        // Validate budget exists and belongs to user
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));
        
        if (budget.getUser() != null && !budget.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Budget", "user.id", userId);
        }
        
        // Calculate total expenses for this budget period and category
        BigDecimal totalExpenses = expenseRepository.calculateTotalExpensesByUserCategoryAndDateRange(
                userId, 
                budget.getCategory(), 
                budget.getStartDate(), 
                budget.getEndDate()
        );
        
        // Calculate remaining budget
        return budget.getAmount().subtract(totalExpenses);
    }
    
    /**
     * Check if budget is exceeded for a specific budget
     */
    @Override
    @Transactional(readOnly = true)
    public boolean isBudgetExceeded(Long userId, Long budgetId) {
        BigDecimal remainingBudget = calculateRemainingBudget(userId, budgetId);
        return remainingBudget.compareTo(BigDecimal.ZERO) < 0;
    }
    
    /**
     * Get budgets by user for a specific year
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getBudgetsByUserAndYear(Long userId, int year, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        return budgetRepository.findByUserAndYear(userId, year, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Get budgets by user for a specific month and year
     */
    @Override
    @Transactional(readOnly = true)
    public Page<BudgetDto> getBudgetsByUserAndMonth(Long userId, int year, int month, Pageable pageable) {
        findUserOrPlaceholder(userId);
        
        // Validate month
        if (month < 1 || month > 12) {
            throw new ValidationException("Month must be between 1 and 12");
        }
        
        return budgetRepository.findByUserAndMonthAndYear(userId, year, month, pageable)
                .map(this::convertToDto);
    }
    
    /**
     * Convert Budget entity to BudgetDto
     */
    @Override
    public BudgetDto convertToDto(Budget budget) {
        if (budget == null) {
            return null;
        }
        
        BudgetDto dto = new BudgetDto();
        dto.setId(budget.getId());
        dto.setAmount(budget.getAmount());
        
        if (budget.getCategory() != null) {
            dto.setCategoryId(budget.getCategory().getId());
            dto.setCategoryName(budget.getCategory().getName());
            dto.setCategoryColor(budget.getCategory().getColor());
            dto.setCategoryIcon(budget.getCategory().getIcon());
        }
        
        dto.setUserId(budget.getUser().getId());
        dto.setStartDate(budget.getStartDate());
        dto.setEndDate(budget.getEndDate());
        dto.setPeriod(BudgetDto.BudgetPeriod.valueOf(budget.getPeriod().name()));
        dto.setCreatedAt(budget.getCreatedAt());
        dto.setUpdatedAt(budget.getUpdatedAt());
        
        return dto;
    }
    
    /**
     * Convert BudgetDto to Budget entity
     */
    @Override
    public Budget convertToEntity(BudgetDto budgetDto, User user, Category category) {
        if (budgetDto == null) {
            return null;
        }
        
        Budget budget = new Budget();
        budget.setId(budgetDto.getId());
        budget.setAmount(budgetDto.getAmount());
        budget.setCategory(category);
        budget.setUser(user);
        budget.setStartDate(budgetDto.getStartDate());
        budget.setEndDate(budgetDto.getEndDate());
        
        if (budgetDto.getPeriod() != null) {
            budget.setPeriod(Budget.BudgetPeriod.valueOf(budgetDto.getPeriod().name()));
        }
        
        return budget;
    }
    
    /**
     * Check if there are overlapping budgets for the same user and category
     */
    private boolean hasOverlappingBudget(Long userId, Category category, LocalDate startDate, LocalDate endDate, Long excludeBudgetId) {
        List<Budget> overlappingBudgets = budgetRepository.findOverlappingBudgets(userId, category, startDate, endDate, excludeBudgetId);
        return !overlappingBudgets.isEmpty();
    }

    public BudgetDto getBudgetById(Long budgetId) {
        return getBudgetById(resolveUserIdForBudget(budgetId), budgetId);
    }

    public BudgetDto updateBudget(Long budgetId, BudgetDto budgetDto) {
        return updateBudget(resolveUserIdForBudget(budgetId), budgetId, budgetDto);
    }

    public void deleteBudget(Long budgetId) {
        deleteBudget(resolveUserIdForBudget(budgetId), budgetId);
    }

    public List<BudgetDto> getBudgetsByUserId(Long userId) {
        return budgetRepository.findByUserIdOrderByYearDescMonthDesc(userId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<BudgetDto> getBudgetsByUserIdAndMonth(Long userId, int month, int year) {
        return budgetRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public BudgetDto getBudgetByUserIdAndCategoryAndMonth(Long userId, Long categoryId, int month, int year) {
        return budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(userId, categoryId, month, year)
                .map(this::convertToDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Budget not found for user " + userId + ", category " + categoryId + ", month " + month + ", year " + year));
    }

    public Double getTotalBudgetByUserIdAndMonth(Long userId, int month, int year) {
        Double total = budgetRepository.sumAmountByUserIdAndMonthAndYear(userId, month, year);
        return total != null ? total : 0.0;
    }

    public List<BudgetDto> getBudgetsByCategoryId(Long categoryId) {
        return budgetRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<BudgetDto> getBudgetsByUserIdAndYear(Long userId, int year) {
        return budgetRepository.findByUserIdAndYearOrderByMonthDesc(userId, year)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private void normalizeLegacyBudgetDto(BudgetDto budgetDto) {
        if (budgetDto == null) {
            return;
        }
        if (budgetDto.getPeriod() == null) {
            budgetDto.setPeriod(BudgetDto.BudgetPeriod.MONTHLY);
        }
        if (budgetDto.getMonth() != null && budgetDto.getYear() != null &&
                (budgetDto.getStartDate() == null || budgetDto.getEndDate() == null)) {
            budgetDto.setYear(budgetDto.getYear());
            budgetDto.setMonth(budgetDto.getMonth());
        }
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

    private Long resolveUserIdForBudget(Long budgetId) {
        return budgetRepository.findById(budgetId)
                .map(budget -> budget.getUser() != null ? budget.getUser().getId() : 0L)
                .orElse(0L);
    }
}
