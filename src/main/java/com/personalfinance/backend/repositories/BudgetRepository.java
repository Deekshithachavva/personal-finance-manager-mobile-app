package com.personalfinance.backend.repositories;

import com.personalfinance.backend.entities.Budget;
import com.personalfinance.backend.entities.Budget.BudgetPeriod;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Budget entity
 * 
 * Provides database access methods for budget management including
 * CRUD operations, period-based queries, category filtering, and budget validation.
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    /**
     * Find budgets by user
     * 
     * @param user the user to find budgets for
     * @param pageable pagination information
     * @return paginated list of budgets for the user
     */
    Page<Budget> findByUser(User user, Pageable pageable);

    long deleteByUser(User user);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId")
    Page<Budget> findByUser(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Find budgets by user and category
     * 
     * @param user the user to find budgets for
     * @param category the category to filter by
     * @param pageable pagination information
     * @return paginated list of budgets for the user and category
     */
    Page<Budget> findByUserAndCategory(User user, Category category, Pageable pageable);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category = :category")
    Page<Budget> findByUserAndCategory(@Param("userId") Long userId, @Param("category") Category category, Pageable pageable);
    
    /**
     * Find budgets by user and period
     * 
     * @param user the user to find budgets for
     * @param period the budget period to filter by
     * @param pageable pagination information
     * @return paginated list of budgets for the user and period
     */
    Page<Budget> findByUserAndPeriod(User user, BudgetPeriod period, Pageable pageable);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.period = :period")
    Page<Budget> findByUserAndPeriod(@Param("userId") Long userId, @Param("period") BudgetPeriod period, Pageable pageable);
    
    /**
     * Find budgets by user within date range
     * 
     * @param user the user to find budgets for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of budgets that overlap with the date range
     */
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.startDate <= :endDate AND b.endDate >= :startDate")
    Page<Budget> findByUserAndDateOverlap(@Param("user") User user, 
                                          @Param("startDate") LocalDate startDate, 
                                          @Param("endDate") LocalDate endDate, 
                                          Pageable pageable);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.startDate <= :endDate AND b.endDate >= :startDate")
    Page<Budget> findByUserAndDateOverlap(@Param("userId") Long userId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate,
                                          Pageable pageable);
    
    /**
     * Find active budgets by user (budgets that include today's date)
     * 
     * @param user the user to find budgets for
     * @param today today's date
     * @param pageable pagination information
     * @return paginated list of active budgets for the user
     */
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.startDate <= :today AND b.endDate >= :today")
    Page<Budget> findActiveBudgetsByUser(@Param("user") User user, @Param("today") LocalDate today, Pageable pageable);
    
    /**
     * Find budget by user, category, and period that includes a specific date
     * 
     * @param user the user to find budget for
     * @param category the category to filter by
     * @param period the budget period
     * @param date the date to check
     * @return Optional containing the budget if found
     */
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.category = :category AND b.period = :period " +
           "AND b.startDate <= :date AND b.endDate >= :date")
    Optional<Budget> findByUserCategoryPeriodAndDate(@Param("user") User user, 
                                                     @Param("category") Category category,
                                                     @Param("period") BudgetPeriod period,
                                                     @Param("date") LocalDate date);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category = :category AND b.period = :period AND b.startDate <= :date AND b.endDate >= :date")
    Budget findByUserAndCategoryAndPeriodAndDate(@Param("userId") Long userId,
                                                 @Param("category") Category category,
                                                 @Param("period") BudgetPeriod period,
                                                 @Param("date") LocalDate date);
    
    /**
     * Find budgets by user, category, and period
     * 
     * @param user the user to find budgets for
     * @param category the category to filter by
     * @param period the budget period
     * @param pageable pagination information
     * @return paginated list of budgets for the user, category, and period
     */
    Page<Budget> findByUserAndCategoryAndPeriod(User user, Category category, BudgetPeriod period, Pageable pageable);
    
    /**
     * Check if a budget exists for user, category, period, and start date
     * 
     * @param user the user to check for
     * @param category the category to check for
     * @param period the budget period
     * @param startDate the start date to check
     * @return true if budget exists, false otherwise
     */
    boolean existsByUserAndCategoryAndPeriodAndStartDate(User user, Category category, BudgetPeriod period, LocalDate startDate);
    
    /**
     * Find budgets by user and period that start in a specific year
     * 
     * @param user the user to find budgets for
     * @param period the budget period
     * @param year the year to filter by
     * @param pageable pagination information
     * @return paginated list of budgets for the user, period, and year
     */
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.period = :period AND YEAR(b.startDate) = :year")
    Page<Budget> findByUserPeriodAndYear(@Param("user") User user, 
                                         @Param("period") BudgetPeriod period,
                                         @Param("year") int year, 
                                         Pageable pageable);
    
    /**
     * Find budgets by user and period that start in a specific month and year
     * 
     * @param user the user to find budgets for
     * @param period the budget period
     * @param year the year to filter by
     * @param month the month to filter by (1-12)
     * @param pageable pagination information
     * @return paginated list of budgets for the user, period, month, and year
     */
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.period = :period AND YEAR(b.startDate) = :year AND MONTH(b.startDate) = :month")
    Page<Budget> findByUserPeriodAndMonthAndYear(@Param("user") User user, 
                                                 @Param("period") BudgetPeriod period,
                                                 @Param("year") int year, 
                                                 @Param("month") int month, 
                                                 Pageable pageable);
    
    /**
     * Calculate total budgeted amount for user within date range
     * 
     * @param user the user to calculate budgets for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total budgeted amount within the date range
     */
    @Query("SELECT COALESCE(SUM(b.amount), 0) FROM Budget b WHERE b.user = :user AND b.startDate <= :endDate AND b.endDate >= :startDate")
    BigDecimal calculateTotalBudgetedByUserAndDateRange(@Param("user") User user, 
                                                        @Param("startDate") LocalDate startDate, 
                                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(b.amount), 0) FROM Budget b WHERE b.user.id = :userId AND b.startDate <= :endDate AND b.endDate >= :startDate")
    BigDecimal calculateTotalBudgetedAmountByUserAndDateRange(@Param("userId") Long userId,
                                                              @Param("startDate") LocalDate startDate,
                                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND YEAR(b.startDate) = :year")
    Page<Budget> findByUserAndYear(@Param("userId") Long userId, @Param("year") int year, Pageable pageable);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND YEAR(b.startDate) = :year AND MONTH(b.startDate) = :month")
    Page<Budget> findByUserAndMonthAndYear(@Param("userId") Long userId,
                                           @Param("year") int year,
                                           @Param("month") int month,
                                           Pageable pageable);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category = :category " +
           "AND b.startDate <= :endDate AND b.endDate >= :startDate " +
           "AND (:excludeBudgetId IS NULL OR b.id <> :excludeBudgetId)")
    List<Budget> findOverlappingBudgets(@Param("userId") Long userId,
                                        @Param("category") Category category,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate,
                                        @Param("excludeBudgetId") Long excludeBudgetId);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category.id = :categoryId " +
           "AND MONTH(b.startDate) = :month AND YEAR(b.startDate) = :year")
    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(@Param("userId") Long userId,
                                                              @Param("categoryId") Long categoryId,
                                                              @Param("month") int month,
                                                              @Param("year") int year);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId ORDER BY YEAR(b.startDate) DESC, MONTH(b.startDate) DESC")
    List<Budget> findByUserIdOrderByYearDescMonthDesc(@Param("userId") Long userId);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND MONTH(b.startDate) = :month AND YEAR(b.startDate) = :year " +
           "ORDER BY b.startDate DESC")
    List<Budget> findByUserIdAndMonthAndYear(@Param("userId") Long userId,
                                             @Param("month") int month,
                                             @Param("year") int year);

    @Query("SELECT SUM(b.amount) FROM Budget b WHERE b.user.id = :userId AND MONTH(b.startDate) = :month AND YEAR(b.startDate) = :year")
    Double sumAmountByUserIdAndMonthAndYear(@Param("userId") Long userId,
                                            @Param("month") int month,
                                            @Param("year") int year);

    @Query("SELECT b FROM Budget b WHERE b.category.id = :categoryId ORDER BY b.startDate DESC")
    List<Budget> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId AND YEAR(b.startDate) = :year ORDER BY MONTH(b.startDate) DESC")
    List<Budget> findByUserIdAndYearOrderByMonthDesc(@Param("userId") Long userId,
                                                     @Param("year") int year);
}
