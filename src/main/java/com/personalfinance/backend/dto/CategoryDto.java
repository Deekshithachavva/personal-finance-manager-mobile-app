package com.personalfinance.backend.dto;

import com.personalfinance.backend.entities.Category.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Category entity
 * 
 * Used for transferring category data between layers and for API responses.
 * Represents both default and user-specific categories.
 */
public class CategoryDto {
    
    private Long id;
    
    @NotBlank(message = "Category name is required")
    private String name;
    
    @NotNull(message = "Category type is required")
    private CategoryType type;
    
    private String color;
    
    private String icon;

    private String description;
    
    private boolean isDefault;
    
    private Long userId;
    
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    
    // Constructors
    public CategoryDto() {}
    
    public CategoryDto(Long id, String name, CategoryType type, String color, 
                       String icon, boolean isDefault, Long userId, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.color = color;
        this.icon = icon;
        this.isDefault = isDefault;
        this.userId = userId;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public CategoryType getType() {
        return type;
    }
    
    public void setType(CategoryType type) {
        this.type = type;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isDefault() {
        return isDefault;
    }
    
    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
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
    
    @Override
    public String toString() {
        return "CategoryDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", color='" + color + '\'' +
                ", icon='" + icon + '\'' +
                ", isDefault=" + isDefault +
                ", userId=" + userId +
                '}';
    }
}
