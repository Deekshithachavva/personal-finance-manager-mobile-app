package com.personalfinance.backend.dto.validations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Custom validation implementations for financial data.
 */
public class CustomValidations {

    /**
     * Validates email format using regex pattern.
     */
    public static class EmailValidator implements ConstraintValidator<ValidEmail, String> {
        private static final String EMAIL_PATTERN = 
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
            "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        
        private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

        @Override
        public boolean isValid(String email, ConstraintValidatorContext context) {
            if (email == null || email.isEmpty()) {
                return false;
            }
            return pattern.matcher(email).matches();
        }
    }

    /**
     * Validates password strength.
     */
    public static class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
        
        @Override
        public boolean isValid(String password, ConstraintValidatorContext context) {
            if (password == null || password.isEmpty()) {
                return false;
            }
            
            // Password must be at least 6 characters
            if (password.length() < 6) {
                return false;
            }
            
            // Password should not contain common weak patterns
            String[] weakPatterns = {"123456", "password", "qwerty", "abc123"};
            for (String pattern : weakPatterns) {
                if (password.toLowerCase().contains(pattern)) {
                    return false;
                }
            }
            
            return true;
        }
    }

    /**
     * Validates expense amount (must be positive).
     */
    public static class PositiveAmountValidator implements ConstraintValidator<ValidAmount, Double> {
        
        @Override
        public boolean isValid(Double amount, ConstraintValidatorContext context) {
            if (amount == null) {
                return false;
            }
            return amount > 0;
        }
    }

    /**
     * Validates month values (1-12).
     */
    public static class MonthValidator implements ConstraintValidator<ValidMonth, Integer> {
        
        @Override
        public boolean isValid(Integer month, ConstraintValidatorContext context) {
            if (month == null) {
                return false;
            }
            return month >= 1 && month <= 12;
        }
    }

    /**
     * Validates year values (2000 and later).
     */
    public static class YearValidator implements ConstraintValidator<ValidYear, Integer> {
        
        @Override
        public boolean isValid(Integer year, ConstraintValidatorContext context) {
            if (year == null) {
                return false;
            }
            return year >= 2000;
        }
    }

    /**
     * Validates description length and content.
     */
    public static class DescriptionValidator implements ConstraintValidator<ValidDescription, String> {
        
        @Override
        public boolean isValid(String description, ConstraintValidatorContext context) {
            if (description == null || description.trim().isEmpty()) {
                return false;
            }
            
            // Description should not be too long
            if (description.length() > 500) {
                return false;
            }
            
            // Description should not contain only special characters
            String cleanDescription = description.replaceAll("[^a-zA-Z0-9\\s]", "");
            if (cleanDescription.trim().isEmpty()) {
                return false;
            }
            
            return true;
        }
    }

    /**
     * Validates category name format.
     */
    public static class CategoryNameValidator implements ConstraintValidator<ValidCategoryName, String> {
        
        @Override
        public boolean isValid(String name, ConstraintValidatorContext context) {
            if (name == null || name.trim().isEmpty()) {
                return false;
            }
            
            // Name should not be too long
            if (name.length() > 100) {
                return false;
            }
            
            // Name should contain at least one letter
            if (!name.matches(".*[a-zA-Z].*")) {
                return false;
            }
            
            return true;
        }
    }

    /**
     * Validates hex color format.
     */
    public static class ColorValidator implements ConstraintValidator<ValidColor, String> {
        private static final String COLOR_PATTERN = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$";
        
        private static final Pattern pattern = Pattern.compile(COLOR_PATTERN);

        @Override
        public boolean isValid(String color, ConstraintValidatorContext context) {
            if (color == null || color.isEmpty()) {
                return false;
            }
            return pattern.matcher(color).matches();
        }
    }
}