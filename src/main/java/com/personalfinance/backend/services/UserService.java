package com.personalfinance.backend.services;

import com.personalfinance.backend.dto.RegisterRequest;
import com.personalfinance.backend.dto.UserDto;
import com.personalfinance.backend.entities.User;

/**
 * User Service Interface
 * 
 * Defines business logic operations for user management including
 * registration, profile management, and user operations.
 */
public interface UserService {
    
    /**
     * Register a new user
     * 
     * @param registerRequest registration request with user details
     * @return created user DTO
     */
    UserDto registerUser(RegisterRequest registerRequest);
    
    /**
     * Get user by ID
     * 
     * @param userId the user ID
     * @return user DTO
     */
    UserDto getUserById(Long userId);
    
    /**
     * Update user profile
     * 
     * @param userId the user ID
     * @param userDto updated user information
     * @return updated user DTO
     */
    UserDto updateUser(Long userId, UserDto userDto);
    
    /**
     * Delete user by ID
     * 
     * @param userId the user ID
     */
    void deleteUser(Long userId);
    
    /**
     * Change user password
     * 
     * @param userId the user ID
     * @param currentPassword current password
     * @param newPassword new password
     */
    void changePassword(Long userId, String currentPassword, String newPassword);
    
    /**
     * Validate user credentials
     * 
     * @param usernameOrEmail username or email
     * @param password password
     * @return true if credentials are valid
     */
    boolean validateCredentials(String usernameOrEmail, String password);
    
    /**
     * Check if username exists
     * 
     * @param username the username to check
     * @return true if username exists
     */
    boolean usernameExists(String username);
    
    /**
     * Check if email exists
     * 
     * @param email the email to check
     * @return true if email exists
     */
    boolean emailExists(String email);
    
    /**
     * Convert User entity to UserDto
     * 
     * @param user the user entity
     * @return user DTO
     */
    UserDto convertToDto(User user);
    
    /**
     * Convert UserDto to User entity
     * 
     * @param userDto the user DTO
     * @return user entity
     */
    User convertToEntity(UserDto userDto);
}