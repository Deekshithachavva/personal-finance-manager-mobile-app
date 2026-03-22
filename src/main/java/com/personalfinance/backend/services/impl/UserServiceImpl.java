package com.personalfinance.backend.services.impl;

import com.personalfinance.backend.dto.RegisterRequest;
import com.personalfinance.backend.dto.UserDto;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.exceptions.ValidationException;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * User Service Implementation
 * 
 * Implements user management business logic including registration,
 * profile management, and user operations.
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Register a new user
     */
    @Override
    @Transactional
    public UserDto registerUser(RegisterRequest registerRequest) {
        // Validate username and email uniqueness
        if (usernameExists(registerRequest.getUsername())) {
            throw new ValidationException("username", "Username already exists");
        }
        
        if (emailExists(registerRequest.getEmail())) {
            throw new ValidationException("email", "Email already exists");
        }
        
        // Create user entity
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setCurrency(registerRequest.getCurrency());
        
        // Save user
        User savedUser = userRepository.save(user);
        
        return convertToDto(savedUser);
    }
    
    /**
     * Get user by ID
     */
    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        return convertToDto(user);
    }
    
    /**
     * Update user profile
     */
    @Override
    @Transactional
    public UserDto updateUser(Long userId, UserDto userDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        // Update user fields
        if (userDto.getUsername() != null && !userDto.getUsername().equals(user.getUsername())) {
            if (usernameExists(userDto.getUsername())) {
                throw new ValidationException("username", "Username already exists");
            }
            user.setUsername(userDto.getUsername());
        }
        
        if (userDto.getEmail() != null && !userDto.getEmail().equals(user.getEmail())) {
            if (emailExists(userDto.getEmail())) {
                throw new ValidationException("email", "Email already exists");
            }
            user.setEmail(userDto.getEmail());
        }
        
        if (userDto.getFirstName() != null) {
            user.setFirstName(userDto.getFirstName());
        }
        
        if (userDto.getLastName() != null) {
            user.setLastName(userDto.getLastName());
        }
        
        if (userDto.getCurrency() != null) {
            user.setCurrency(userDto.getCurrency());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        
        User updatedUser = userRepository.save(user);
        
        return convertToDto(updatedUser);
    }
    
    /**
     * Delete user by ID
     */
    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        userRepository.delete(user);
    }
    
    /**
     * Change user password
     */
    @Override
    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        // Validate current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ValidationException("currentPassword", "Current password is incorrect");
        }
        
        // Validate new password
        if (newPassword == null || newPassword.length() < 6) {
            throw new ValidationException("newPassword", "Password must be at least 6 characters long");
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        
        userRepository.save(user);
    }
    
    /**
     * Validate user credentials
     */
    @Override
    @Transactional(readOnly = true)
    public boolean validateCredentials(String usernameOrEmail, String password) {
        Optional<User> userOpt;
        
        if (usernameOrEmail.contains("@")) {
            userOpt = userRepository.findByEmail(usernameOrEmail);
        } else {
            userOpt = userRepository.findByUsername(usernameOrEmail);
        }
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return passwordEncoder.matches(password, user.getPasswordHash());
        }
        
        return false;
    }
    
    /**
     * Check if username exists
     */
    @Override
    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
    
    /**
     * Check if email exists
     */
    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * Convert User entity to UserDto
     */
    @Override
    public UserDto convertToDto(User user) {
        if (user == null) {
            return null;
        }
        
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getCurrency(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
    
    /**
     * Convert UserDto to User entity
     */
    @Override
    public User convertToEntity(UserDto userDto) {
        if (userDto == null) {
            return null;
        }
        
        User user = new User();
        user.setId(userDto.getId());
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setCurrency(userDto.getCurrency());
        user.setCreatedAt(userDto.getCreatedAt());
        user.setUpdatedAt(userDto.getUpdatedAt());
        
        return user;
    }
}