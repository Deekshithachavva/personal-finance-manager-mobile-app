package com.personalfinance.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BudgetDto {

    private Long id;

    @NotNull(message = "Budget amount is required")
    @DecimalMin(value = "0.01", message = "Budget amount must be greater than zero")
    private BigDecimal amount;

    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private String categoryIcon;
    private Long userId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Budget period is required")
    private BudgetPeriod period;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryColor() {
        return categoryColor;
    }

    public void setCategoryColor(String categoryColor) {
        this.categoryColor = categoryColor;
    }

    public String getCategoryIcon() {
        return categoryIcon;
    }

    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public BudgetPeriod getPeriod() {
        return period;
    }

    public void setPeriod(BudgetPeriod period) {
        this.period = period;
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
