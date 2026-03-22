package com.personalfinance.backend.models.ai;

/**
 * Represents spending breakdown by category for AI insights.
 */
public class CategoryBreakdown {
    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private String categoryIcon;
    private double amount;
    private double percentage;

    public CategoryBreakdown() {}

    public CategoryBreakdown(Long categoryId, String categoryName, String categoryColor,
                           String categoryIcon, double amount, double percentage) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryColor = categoryColor;
        this.categoryIcon = categoryIcon;
        this.amount = amount;
        this.percentage = percentage;
    }

    // Getters and Setters
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategoryColor() { return categoryColor; }
    public void setCategoryColor(String categoryColor) { this.categoryColor = categoryColor; }

    public String getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
}
