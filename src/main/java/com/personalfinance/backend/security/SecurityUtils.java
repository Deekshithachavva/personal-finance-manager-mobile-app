package com.personalfinance.backend.security;

import org.springframework.stereotype.Component;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Security utility class providing additional security measures.
 */
@Component
public class SecurityUtils {

    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom;
    
    // Rate limiting storage
    private final ConcurrentHashMap<String, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();
    
    // Rate limiting configuration
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final long RATE_LIMIT_WINDOW_MS = 60000; // 1 minute

    public SecurityUtils() {
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generates a secure random token.
     * 
     * @param length The length of the token
     * @return A secure random token
     */
    public String generateSecureToken(int length) {
        byte[] tokenBytes = new byte[length];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    /**
     * Hashes a password using BCrypt.
     * 
     * @param password The plain text password
     * @return The hashed password
     */
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    /**
     * Validates a password against its hash.
     * 
     * @param rawPassword The plain text password
     * @param hashedPassword The hashed password
     * @return True if password matches, false otherwise
     */
    public boolean validatePassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }

    /**
     * Generates a salt for password hashing.
     * 
     * @return A base64 encoded salt
     */
    public String generateSalt() {
        byte[] salt = new byte[16];
        secureRandom.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Creates a SHA-256 hash of the input.
     * 
     * @param input The input string to hash
     * @return The SHA-256 hash as a hex string
     */
    public String createHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error creating hash", e);
        }
    }

    /**
     * Checks if an IP address is rate limited.
     * 
     * @param ipAddress The IP address to check
     * @return True if rate limited, false otherwise
     */
    public boolean isRateLimited(String ipAddress) {
        long currentTime = System.currentTimeMillis();
        RateLimitInfo rateLimitInfo = rateLimitMap.get(ipAddress);
        
        if (rateLimitInfo == null) {
            // First request from this IP
            rateLimitMap.put(ipAddress, new RateLimitInfo(currentTime, 1));
            return false;
        }
        
        // Check if we're still in the same time window
        if (currentTime - rateLimitInfo.windowStart < RATE_LIMIT_WINDOW_MS) {
            // Increment request count
            rateLimitInfo.requestCount.incrementAndGet();
            
            // Check if over the limit
            if (rateLimitInfo.requestCount.get() > MAX_REQUESTS_PER_MINUTE) {
                return true; // Rate limited
            }
        } else {
            // Reset window and count
            rateLimitInfo.windowStart = currentTime;
            rateLimitInfo.requestCount.set(1);
        }
        
        return false; // Not rate limited
    }

    /**
     * Clears expired rate limit entries.
     */
    public void cleanupRateLimits() {
        long currentTime = System.currentTimeMillis();
        rateLimitMap.entrySet().removeIf(entry -> 
            currentTime - entry.getValue().windowStart > RATE_LIMIT_WINDOW_MS * 2
        );
    }

    /**
     * Validates JWT token format (basic validation).
     * 
     * @param token The JWT token to validate
     * @return True if format is valid, false otherwise
     */
    public boolean isValidJwtFormat(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        
        // Basic JWT format: header.payload.signature
        String[] parts = token.split("\\.");
        return parts.length == 3 && 
               !parts[0].isEmpty() && 
               !parts[1].isEmpty() && 
               !parts[2].isEmpty();
    }

    /**
     * Checks if a string contains only safe characters for usernames.
     * 
     * @param username The username to validate
     * @return True if safe, false otherwise
     */
    public boolean isSafeUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        // Allow only alphanumeric, underscore, and hyphen
        return username.matches("^[a-zA-Z0-9_-]{3,50}$");
    }

    /**
     * Checks if an email domain is from a reputable provider.
     * 
     * @param email The email to check
     * @return True if from reputable domain, false otherwise
     */
    public boolean isReputableEmailDomain(String email) {
        if (email == null || !email.contains("@")) {
            return false;
        }
        
        String domain = email.substring(email.lastIndexOf("@") + 1).toLowerCase();
        
        // List of reputable email domains
        String[] reputableDomains = {
            "gmail.com", "yahoo.com", "outlook.com", "hotmail.com",
            "icloud.com", "aol.com", "protonmail.com", "zoho.com"
        };
        
        for (String reputableDomain : reputableDomains) {
            if (domain.equals(reputableDomain)) {
                return true;
            }
        }
        
        // Allow custom domains (company emails)
        return domain.contains(".");
    }

    /**
     * Generates a secure session ID.
     * 
     * @return A secure session ID
     */
    public String generateSessionId() {
        return generateSecureToken(32);
    }

    /**
     * Checks if a password is commonly used (weak).
     * 
     * @param password The password to check
     * @return True if password is weak/common, false otherwise
     */
    public boolean isWeakPassword(String password) {
        if (password == null || password.length() < 6) {
            return true;
        }
        
        // Common weak passwords
        String[] weakPasswords = {
            "123456", "password", "123456789", "qwerty", "abc123",
            "password123", "admin", "letmein", "welcome", "monkey"
        };
        
        String lowerPassword = password.toLowerCase();
        for (String weakPassword : weakPasswords) {
            if (lowerPassword.equals(weakPassword)) {
                return true;
            }
        }
        
        // Check for simple patterns
        if (password.matches("^(.)\\1{2,}$")) { // Repeated characters
            return true;
        }
        
        if (password.matches("^123456$|^654321$|^abcdef$|^fedcba$")) { // Sequential patterns
            return true;
        }
        
        return false;
    }

    /**
     * Cleans up sensitive data from logs.
     * 
     * @param logMessage The log message to clean
     * @return Cleaned log message with sensitive data masked
     */
    public String sanitizeLogMessage(String logMessage) {
        if (logMessage == null) {
            return null;
        }
        
        // Mask email addresses
        logMessage = logMessage.replaceAll("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", "[EMAIL_REDACTED]");
        
        // Mask credit card numbers (simple pattern)
        logMessage = logMessage.replaceAll("\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}", "[CARD_REDACTED]");
        
        // Mask passwords
        logMessage = logMessage.replaceAll("(?i)(password|pwd|pass)\\s*[:=]\\s*[^\\s]+", "$1=[REDACTED]");
        
        return logMessage;
    }

    /**
     * Inner class to track rate limit information.
     */
    private static class RateLimitInfo {
        long windowStart;
        AtomicInteger requestCount;

        RateLimitInfo(long windowStart, int initialCount) {
            this.windowStart = windowStart;
            this.requestCount = new AtomicInteger(initialCount);
        }
    }
}