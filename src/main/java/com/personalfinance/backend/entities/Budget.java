package com.personalfinance.backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Budget entity representing user budget limits for categories
 * 
 * Budgets define spending limits for specific categories over
 * defined periods (weekly, monthly, yearly).
 */
@Entity
@Table(name = "budgets", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_category_id", columnList = "category_id"),
    @Index(name = "idx_start_date", columnList = "start_date"),
    @Index(name = "idx_end_date", columnList = "end_date")
}, uniqueConstraints = {
    @UniqueConstraint(
        name = "unique_category_period",
        columnNames = {"user_id", "category_id", "period", "start_date"}
    )
})
public class Budget {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @NotNull(message = "Budget amount is required")
    @DecimalMin(value = "0.01", message = "Budget amount must be greater than zero")
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @NotNull(message = "Budget period is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BudgetPeriod period;
    
    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public Budget() {}
    
    public Budget(Category category, User user, BigDecimal amount, BudgetPeriod period, 
                  LocalDate startDate, LocalDate endDate) {
        this.category = category;
        this.user = user;
        this.amount = amount;
        this.period = period;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setAmount(double amount) {
        this.amount = BigDecimal.valueOf(amount);
    }
    
    public BudgetPeriod getPeriod() {
        return period;
    }
    
    public void setPeriod(BudgetPeriod period) {
        this.period = period;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getMonth() {
        return startDate != null ? startDate.getMonthValue() : null;
    }

    public void setMonth(int month) {
        int safeYear = getYear() != null ? getYear() : LocalDate.now().getYear();
        updateDateRange(safeYear, month);
    }

    public Integer getYear() {
        return startDate != null ? startDate.getYear() : null;
    }

    public void setYear(int year) {
        int safeMonth = getMonth() != null ? getMonth() : 1;
        updateDateRange(year, safeMonth);
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", categoryId=" + (category != null ? category.getId() : null) +
                ", userId=" + (user != null ? user.getId() : null) +
                ", amount=" + amount +
                ", period=" + period +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
    
    /**
     * Enum representing the budget period
     */
    public enum BudgetPeriod {
        WEEKLY,
        MONTHLY,
        YEARLY
    }

    private void updateDateRange(int year, int month) {
        LocalDate normalizedStart = LocalDate.of(year, month, 1);
        this.startDate = normalizedStart;
        this.endDate = switch (period != null ? period : BudgetPeriod.MONTHLY) {
            case WEEKLY -> normalizedStart.plusDays(6);
            case YEARLY -> normalizedStart.withMonth(12).withDayOfMonth(31);
            case MONTHLY -> normalizedStart.withDayOfMonth(normalizedStart.lengthOfMonth());
        };
        if (period == null) {
            this.period = BudgetPeriod.MONTHLY;
        }
    }
}
