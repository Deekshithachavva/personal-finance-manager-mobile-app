package com.personalfinance.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for validation errors
 * 
 * This exception is thrown when input validation fails for user input,
 * such as invalid email format, password requirements, etc.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ValidationException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    private String field;
    private String message;
    
    /**
     * Constructor for validation exception
     * 
     * @param field the field that failed validation
     * @param message the validation error message
     */
    public ValidationException(String field, String message) {
        super(String.format("Validation failed for field '%s': %s", field, message));
        this.field = field;
        this.message = message;
    }
    
    /**
     * Constructor for validation exception with custom message
     * 
     * @param message the validation error message
     */
    public ValidationException(String message) {
        super(message);
        this.message = message;
    }
    
    public String getField() {
        return field;
    }
    
    public String getValidationMessage() {
        return message;
    }
}