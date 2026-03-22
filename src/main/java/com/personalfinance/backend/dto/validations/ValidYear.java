package com.personalfinance.backend.dto.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for year validation (2000 and later).
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomValidations.YearValidator.class)
public @interface ValidYear {
    String message() default "Year must be 2000 or later";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}