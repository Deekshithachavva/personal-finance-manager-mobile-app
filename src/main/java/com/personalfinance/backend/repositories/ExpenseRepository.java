package com.personalfinance.backend.repositories;

import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Expense;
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
 * Repository interface for Expense entity
 * 
 * Provides database access methods for expense management including
 * CRUD operations, date-based queries, category filtering, and aggregation.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    /**
     * Find expenses by user
     * 
     * @param user the user to find expenses for
     * @param pageable pagination information
     * @return paginated list of expenses for the user
     */
    Page<Expense> findByUser(User user, Pageable pageable);

    long deleteByUser(User user);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId")
    Page<Expense> findByUser(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Find expenses by user and category
     * 
     * @param user the user to find expenses for
     * @param category the category to filter by
     * @param pageable pagination information
     * @return paginated list of expenses for the user and category
     */
    Page<Expense> findByUserAndCategory(User user, Category category, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.category = :category")
    Page<Expense> findByUserAndCategory(@Param("userId") Long userId, @Param("category") Category category, Pageable pageable);
    
    /**
     * Find expenses by user within date range
     * 
     * @param user the user to find expenses for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of expenses within the date range
     */
    Page<Expense> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    Page<Expense> findByUserAndDateBetween(@Param("userId") Long userId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate,
                                           Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    List<Expense> findByUserAndDateBetween(@Param("userId") Long userId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
    
    /**
     * Find expenses by user, category, and date range
     * 
     * @param user the user to find expenses for
     * @param category the category to filter by
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of expenses for the user, category, and date range
     */
    Page<Expense> findByUserAndCategoryAndDateBetween(User user, Category category, 
                                                      LocalDate startDate, LocalDate endDate, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.category = :category AND e.date BETWEEN :startDate AND :endDate")
    Page<Expense> findByUserAndCategoryAndDateBetween(@Param("userId") Long userId,
                                                      @Param("category") Category category,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate,
                                                      Pageable pageable);
    
    /**
     * Find recurring expenses by user
     * 
     * @param user the user to find recurring expenses for
     * @return list of recurring expenses for the user
     */
    List<Expense> findByUserAndIsRecurringTrue(User user);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.isRecurring = true")
    List<Expense> findByUserAndIsRecurringTrue(@Param("userId") Long userId);
    
    /**
     * Calculate total expenses for user within date range
     * 
     * @param user the user to calculate expenses for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total amount of expenses within the date range
     */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user = :user AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalExpensesByUserAndDateRange(@Param("user") User user, 
                                                        @Param("startDate") LocalDate startDate, 
                                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalExpensesByUserAndDateRange(@Param("userId") Long userId,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);
    
    /**
     * Calculate total expenses by category for user within date range
     * 
     * @param user the user to calculate expenses for
     * @param category the category to filter by
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total amount of expenses for the category within the date range
     */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user = :user AND e.category = :category AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalExpensesByUserCategoryAndDateRange(@Param("user") User user, 
                                                                @Param("category") Category category,
                                                                @Param("startDate") LocalDate startDate, 
                                                                @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId AND e.category = :category AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalExpensesByUserCategoryAndDateRange(@Param("userId") Long userId,
                                                                @Param("category") Category category,
                                                                @Param("startDate") LocalDate startDate,
                                                                @Param("endDate") LocalDate endDate);
    
    /**
     * Find expenses by user for a specific month and year
     * 
     * @param user the user to find expenses for
     * @param year the year to filter by
     * @param month the month to filter by (1-12)
     * @param pageable pagination information
     * @return paginated list of expenses for the specified month and year
     */
    @Query("SELECT e FROM Expense e WHERE e.user = :user AND YEAR(e.date) = :year AND MONTH(e.date) = :month")
    Page<Expense> findByUserAndMonthAndYear(@Param("user") User user, 
                                            @Param("year") int year, 
                                            @Param("month") int month, 
                                            Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND YEAR(e.date) = :year AND MONTH(e.date) = :month")
    Page<Expense> findByUserAndMonthAndYear(@Param("userId") Long userId,
                                            @Param("year") int year,
                                            @Param("month") int month,
                                            Pageable pageable);
    
    /**
     * Find expenses by user for a specific year
     * 
     * @param user the user to find expenses for
     * @param year the year to filter by
     * @param pageable pagination information
     * @return paginated list of expenses for the specified year
     */
    @Query("SELECT e FROM Expense e WHERE e.user = :user AND YEAR(e.date) = :year")
    Page<Expense> findByUserAndYear(@Param("user") User user, @Param("year") int year, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND YEAR(e.date) = :year")
    Page<Expense> findByUserAndYear(@Param("userId") Long userId, @Param("year") int year, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND YEAR(e.date) = :year")
    List<Expense> findByUserAndYear(@Param("userId") Long userId, @Param("year") int year);
    
    /**
     * Find expenses by user and recurring status
     * 
     * @param user the user to find expenses for
     * @param isRecurring the recurring status to filter by
     * @param pageable pagination information
     * @return paginated list of expenses with the specified recurring status
     */
    Page<Expense> findByUserAndIsRecurring(User user, boolean isRecurring, Pageable pageable);
    
    /**
     * Find expenses by user with category information
     * 
     * @param user the user to find expenses for
     * @param pageable pagination information
     * @return paginated list of expenses with category information loaded
     */
    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.category WHERE e.user = :user")
    Page<Expense> findByUserWithCategory(@Param("user") User user, Pageable pageable);
    
    /**
     * Find expenses by user and category with category information
     * 
     * @param user the user to find expenses for
     * @param category the category to filter by
     * @param pageable pagination information
     * @return paginated list of expenses with category information loaded
     */
    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.category WHERE e.user = :user AND e.category = :category")
    Page<Expense> findByUserAndCategoryWithCategory(@Param("user") User user, 
                                                    @Param("category") Category category, 
                                                    Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    List<Expense> findByUserIdAndDateBetween(@Param("userId") Long userId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.category.id = :categoryId AND e.date BETWEEN :startDate AND :endDate")
    List<Expense> findByUserIdAndCategoryIdAndDateBetween(@Param("userId") Long userId,
                                                          @Param("categoryId") Long categoryId,
                                                          @Param("startDate") LocalDate startDate,
                                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    long countByUserAndDateBetween(@Param("userId") Long userId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);

    @Query("SELECT MIN(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal findMinExpenseByUserAndDateRange(@Param("userId") Long userId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    @Query("SELECT MAX(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal findMaxExpenseByUserAndDateRange(@Param("userId") Long userId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    default BigDecimal findMedianExpenseByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        List<Expense> expenses = findByUserIdAndDateBetween(userId, startDate, endDate);
        if (expenses.isEmpty()) {
            return BigDecimal.ZERO;
        }
        List<BigDecimal> amounts = expenses.stream()
                .map(Expense::getAmount)
                .sorted()
                .toList();
        int middle = amounts.size() / 2;
        if (amounts.size() % 2 == 0) {
            return amounts.get(middle - 1).add(amounts.get(middle))
                    .divide(BigDecimal.valueOf(2));
        }
        return amounts.get(middle);
    }

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId ORDER BY e.date DESC")
    List<Expense> findByUserIdOrderByDateDesc(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.category.id = :categoryId ORDER BY e.date DESC")
    List<Expense> findByUserIdAndCategoryIdOrderByDateDesc(@Param("userId") Long userId,
                                                           @Param("categoryId") Long categoryId,
                                                           Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate ORDER BY e.date DESC")
    List<Expense> findByUserIdAndDateBetweenOrderByDateDesc(@Param("userId") Long userId,
                                                            @Param("startDate") LocalDate startDate,
                                                            @Param("endDate") LocalDate endDate,
                                                            Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId AND e.category.id = :categoryId " +
           "AND e.date BETWEEN :startDate AND :endDate ORDER BY e.date DESC")
    List<Expense> findByUserIdAndCategoryIdAndDateBetweenOrderByDateDesc(@Param("userId") Long userId,
                                                                         @Param("categoryId") Long categoryId,
                                                                         @Param("startDate") LocalDate startDate,
                                                                         @Param("endDate") LocalDate endDate,
                                                                         Pageable pageable);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId")
    Double sumAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId")
    Long countByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(e.amount) FROM Expense e WHERE e.user.id = :userId")
    Double findAverageAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT MAX(e.amount) FROM Expense e WHERE e.user.id = :userId")
    Double findMaxAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT MIN(e.amount) FROM Expense e WHERE e.user.id = :userId")
    Double findMinAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.category.id = :categoryId")
    Double sumAmountByUserIdAndCategoryId(@Param("userId") Long userId,
                                          @Param("categoryId") Long categoryId);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND MONTH(e.date) = :month AND YEAR(e.date) = :year")
    Double sumAmountByUserIdAndMonthAndYear(@Param("userId") Long userId,
                                            @Param("month") int month,
                                            @Param("year") int year);

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId AND e.isRecurring = true " +
           "AND e.date >= :startDate")
    Long countRecurringExpenses(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);

    default Long countRecurringExpenses(Long userId, int months) {
        return countRecurringExpenses(userId, LocalDate.now().minusMonths(months));
    }

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.isRecurring = true " +
           "AND e.date >= :startDate")
    Double sumRecurringExpenses(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);

    default Double sumRecurringExpenses(Long userId, int months) {
        return sumRecurringExpenses(userId, LocalDate.now().minusMonths(months));
    }

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND YEAR(e.date) = :year")
    Double sumAmountByUserIdAndYear(@Param("userId") Long userId, @Param("year") int year);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    Double sumAmountByUserIdAndDateBetween(@Param("userId") Long userId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = :userId AND e.category.id = :categoryId " +
           "AND e.date BETWEEN :startDate AND :endDate")
    Double sumAmountByUserIdAndCategoryIdAndDateBetween(@Param("userId") Long userId,
                                                        @Param("categoryId") Long categoryId,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT e FROM Expense e WHERE e.category.id = :categoryId ORDER BY e.date DESC")
    List<Expense> findByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT SQRT(AVG((e.amount * e.amount)) - POWER(AVG(e.amount), 2)) FROM Expense e WHERE e.user.id = :userId")
    Double findStandardDeviationByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.user.id = :userId AND e.date BETWEEN :startDate AND :endDate")
    Long countByUserIdAndDateBetween(@Param("userId") Long userId,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);
}
