package com.personalfinance.backend.dto.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for description validation.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomValidations.DescriptionValidator.class)
public @interface ValidDescription {
    String message() default "Description must not be empty and contain valid content";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}