package com.personalfinance.backend.dto.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for password validation.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomValidations.PasswordValidator.class)
public @interface ValidPassword {
    String message() default "Password must be at least 6 characters and not contain common weak patterns";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}