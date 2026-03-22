package com.personalfinance.backend.models.analytics;

public class CategoryBreakdown {
    private String categoryName;
    private double amount;
    private double percentage;
    private String categoryColor;
    private String categoryIcon;

    public CategoryBreakdown() {
    }

    public CategoryBreakdown(String categoryName, double amount, double percentage, String categoryColor, String categoryIcon) {
        this.categoryName = categoryName;
        this.amount = amount;
        this.percentage = percentage;
        this.categoryColor = categoryColor;
        this.categoryIcon = categoryIcon;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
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
}
