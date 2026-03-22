package com.personalfinance.backend.repositories;

import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Income;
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

/**
 * Repository interface for Income entity
 * 
 * Provides database access methods for income management including
 * CRUD operations, date-based queries, category filtering, and aggregation.
 */
@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {
    
    /**
     * Find income by user
     * 
     * @param user the user to find income for
     * @param pageable pagination information
     * @return paginated list of income for the user
     */
    Page<Income> findByUser(User user, Pageable pageable);

    long deleteByUser(User user);
    
    /**
     * Find income by user and category
     * 
     * @param user the user to find income for
     * @param category the category to filter by
     * @param pageable pagination information
     * @return paginated list of income for the user and category
     */
    Page<Income> findByUserAndCategory(User user, Category category, Pageable pageable);
    
    /**
     * Find income by user within date range
     * 
     * @param user the user to find income for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of income within the date range
     */
    Page<Income> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * Find income by user, category, and date range
     * 
     * @param user the user to find income for
     * @param category the category to filter by
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return paginated list of income for the user, category, and date range
     */
    Page<Income> findByUserAndCategoryAndDateBetween(User user, Category category, 
                                                     LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    /**
     * Find recurring income by user
     * 
     * @param user the user to find recurring income for
     * @return list of recurring income for the user
     */
    List<Income> findByUserAndIsRecurringTrue(User user);
    
    /**
     * Calculate total income for user within date range
     * 
     * @param user the user to calculate income for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total amount of income within the date range
     */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user = :user AND i.date BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalIncomeByUserAndDateRange(@Param("user") User user, 
                                                      @Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);
    
    /**
     * Calculate total income by category for user within date range
     * 
     * @param user the user to calculate income for
     * @param category the category to filter by
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return total amount of income for the category within the date range
     */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user = :user AND i.category = :category AND i.date BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalIncomeByUserCategoryAndDateRange(@Param("user") User user, 
                                                              @Param("category") Category category,
                                                              @Param("startDate") LocalDate startDate, 
                                                              @Param("endDate") LocalDate endDate);
    
    /**
     * Find income by user for a specific month and year
     * 
     * @param user the user to find income for
     * @param year the year to filter by
     * @param month the month to filter by (1-12)
     * @param pageable pagination information
     * @return paginated list of income for the specified month and year
     */
    @Query("SELECT i FROM Income i WHERE i.user = :user AND YEAR(i.date) = :year AND MONTH(i.date) = :month")
    Page<Income> findByUserAndMonthAndYear(@Param("user") User user, 
                                           @Param("year") int year, 
                                           @Param("month") int month, 
                                           Pageable pageable);
    
    /**
     * Find income by user for a specific year
     * 
     * @param user the user to find income for
     * @param year the year to filter by
     * @param pageable pagination information
     * @return paginated list of income for the specified year
     */
    @Query("SELECT i FROM Income i WHERE i.user = :user AND YEAR(i.date) = :year")
    Page<Income> findByUserAndYear(@Param("user") User user, @Param("year") int year, Pageable pageable);
    
    /**
     * Find income by user and recurring status
     * 
     * @param user the user to find income for
     * @param isRecurring the recurring status to filter by
     * @param pageable pagination information
     * @return paginated list of income with the specified recurring status
     */
    Page<Income> findByUserAndIsRecurring(User user, boolean isRecurring, Pageable pageable);
    
    /**
     * Find income by user with category information
     * 
     * @param user the user to find income for
     * @param pageable pagination information
     * @return paginated list of income with category information loaded
     */
    @Query("SELECT i FROM Income i LEFT JOIN FETCH i.category WHERE i.user = :user")
    Page<Income> findByUserWithCategory(@Param("user") User user, Pageable pageable);
    
    /**
     * Find income by user and category with category information
     * 
     * @param user the user to find income for
     * @param category the category to filter by
     * @param pageable pagination information
     * @return paginated list of income with category information loaded
     */
    @Query("SELECT i FROM Income i LEFT JOIN FETCH i.category WHERE i.user = :user AND i.category = :category")
    Page<Income> findByUserAndCategoryWithCategory(@Param("user") User user, 
                                                   @Param("category") Category category, 
                                                   Pageable pageable);
}
