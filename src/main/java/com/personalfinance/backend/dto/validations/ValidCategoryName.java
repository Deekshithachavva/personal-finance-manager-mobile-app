package com.personalfinance.backend.dto.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for category name validation.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomValidations.CategoryNameValidator.class)
public @interface ValidCategoryName {
    String message() default "Category name must be valid and contain at least one letter";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}