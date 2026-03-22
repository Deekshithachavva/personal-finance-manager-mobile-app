package com.personalfinance.backend.security;

import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

/**
 * Utility class for input sanitization and SQL injection prevention.
 */
@Component
public class InputSanitizer {

    // SQL injection patterns
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "(?i).*\\b(union|select|insert|update|delete|drop|create|alter|exec|execute)\\b.*"
    );
    
    // XSS patterns
    private static final Pattern XSS_PATTERN = Pattern.compile(
        "(?i).*<script.*>.*</script>.*"
    );
    
    // Path traversal patterns
    private static final Pattern PATH_TRAVERSAL_PATTERN = Pattern.compile(
        "(?i).*\\.\\./.*"
    );
    
    // Dangerous characters for file paths
    private static final Pattern FILE_PATH_PATTERN = Pattern.compile(
        "[<>:\"/\\\\|?*]"
    );

    /**
     * Sanitizes user input to prevent SQL injection and other attacks.
     * 
     * @param input The input string to sanitize
     * @return Sanitized string or null if input is dangerous
     */
    public String sanitizeInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }
        
        String trimmedInput = input.trim();
        
        // Check for SQL injection patterns
        if (SQL_INJECTION_PATTERN.matcher(trimmedInput).matches()) {
            return null; // Reject potentially dangerous input
        }
        
        // Check for XSS patterns
        if (XSS_PATTERN.matcher(trimmedInput).matches()) {
            return null; // Reject potentially dangerous input
        }
        
        // Check for path traversal attempts
        if (PATH_TRAVERSAL_PATTERN.matcher(trimmedInput).matches()) {
            return null; // Reject potentially dangerous input
        }
        
        // Remove or escape dangerous characters
        return escapeDangerousCharacters(trimmedInput);
    }
    
    /**
     * Sanitizes file paths to prevent directory traversal attacks.
     * 
     * @param filePath The file path to sanitize
     * @return Sanitized file path or null if dangerous
     */
    public String sanitizeFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return null;
        }
        
        String trimmedPath = filePath.trim();
        
        // Check for path traversal attempts
        if (PATH_TRAVERSAL_PATTERN.matcher(trimmedPath).matches()) {
            return null;
        }
        
        // Check for dangerous file path characters
        if (FILE_PATH_PATTERN.matcher(trimmedPath).find()) {
            return null;
        }
        
        // Normalize path separators
        return trimmedPath.replace("\\", "/");
    }
    
    /**
     * Sanitizes email addresses.
     * 
     * @param email The email to sanitize
     * @return Sanitized email or null if invalid
     */
    public String sanitizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        
        String trimmedEmail = email.trim().toLowerCase();
        
        // Basic email format check
        if (!trimmedEmail.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            return null;
        }
        
        // Check for SQL injection in email
        if (SQL_INJECTION_PATTERN.matcher(trimmedEmail).matches()) {
            return null;
        }
        
        return trimmedEmail;
    }
    
    /**
     * Sanitizes usernames.
     * 
     * @param username The username to sanitize
     * @return Sanitized username or null if invalid
     */
    public String sanitizeUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        
        String trimmedUsername = username.trim();
        
        // Check length
        if (trimmedUsername.length() < 3 || trimmedUsername.length() > 50) {
            return null;
        }
        
        // Check for SQL injection
        if (SQL_INJECTION_PATTERN.matcher(trimmedUsername).matches()) {
            return null;
        }
        
        // Check for XSS
        if (XSS_PATTERN.matcher(trimmedUsername).matches()) {
            return null;
        }
        
        // Allow alphanumeric characters, underscores, and hyphens
        if (!trimmedUsername.matches("^[a-zA-Z0-9_-]+$")) {
            return null;
        }
        
        return trimmedUsername;
    }
    
    /**
     * Sanitizes descriptions and text content.
     * 
     * @param description The description to sanitize
     * @return Sanitized description or null if invalid
     */
    public String sanitizeDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return null;
        }
        
        String trimmedDescription = description.trim();
        
        // Check length
        if (trimmedDescription.length() > 1000) {
            return null;
        }
        
        // Check for SQL injection
        if (SQL_INJECTION_PATTERN.matcher(trimmedDescription).matches()) {
            return null;
        }
        
        // Check for XSS
        if (XSS_PATTERN.matcher(trimmedDescription).matches()) {
            return null;
        }
        
        // Remove or escape HTML tags
        return escapeHtml(trimmedDescription);
    }
    
    /**
     * Sanitizes category names.
     * 
     * @param categoryName The category name to sanitize
     * @return Sanitized category name or null if invalid
     */
    public String sanitizeCategoryName(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            return null;
        }
        
        String trimmedName = categoryName.trim();
        
        // Check length
        if (trimmedName.length() > 100) {
            return null;
        }
        
        // Check for SQL injection
        if (SQL_INJECTION_PATTERN.matcher(trimmedName).matches()) {
            return null;
        }
        
        // Check for XSS
        if (XSS_PATTERN.matcher(trimmedName).matches()) {
            return null;
        }
        
        // Remove dangerous characters but allow letters, numbers, spaces, and some punctuation
        return trimmedName.replaceAll("[^a-zA-Z0-9\\s\\-_.()]", "");
    }
    
    /**
     * Escapes HTML characters to prevent XSS attacks.
     * 
     * @param input The input string
     * @return HTML-escaped string
     */
    private String escapeHtml(String input) {
        if (input == null) {
            return null;
        }
        
        return input.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;");
    }
    
    /**
     * Escapes dangerous characters in strings.
     * 
     * @param input The input string
     * @return String with dangerous characters escaped
     */
    private String escapeDangerousCharacters(String input) {
        if (input == null) {
            return null;
        }
        
        // Remove null bytes and other control characters
        return input.replaceAll("[\\x00-\\x1F\\x7F]", "");
    }
    
    /**
     * Validates that a numeric value is within safe bounds.
     * 
     * @param value The numeric value to validate
     * @param min The minimum allowed value
     * @param max The maximum allowed value
     * @return True if value is within bounds, false otherwise
     */
    public boolean validateNumericBounds(double value, double min, double max) {
        return value >= min && value <= max;
    }
    
    /**
     * Validates that a string length is within safe bounds.
     * 
     * @param input The string to validate
     * @param minLength The minimum allowed length
     * @param maxLength The maximum allowed length
     * @return True if length is within bounds, false otherwise
     */
    public boolean validateStringLength(String input, int minLength, int maxLength) {
        if (input == null) {
            return false;
        }
        
        int length = input.trim().length();
        return length >= minLength && length <= maxLength;
    }
}
