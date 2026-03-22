package com.personalfinance.backend.repositories;

import com.personalfinance.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity
 * 
 * Provides database access methods for user management including
 * authentication, user lookup, and basic CRUD operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     * 
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     * 
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if username already exists
     * 
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    boolean existsByUsername(String username);
    
    /**
     * Check if email already exists
     * 
     * @param email the email to check
     * @return true if email exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Find user by username with all related data for authentication
     * 
     * @param username the username to search for
     * @return Optional containing the user with all relationships loaded
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.categories c LEFT JOIN FETCH u.expenses e " +
           "LEFT JOIN FETCH u.income i LEFT JOIN FETCH u.budgets b WHERE u.username = :username")
    Optional<User> findByUsernameWithAllData(@Param("username") String username);
    
    /**
     * Find user by email with all related data for authentication
     * 
     * @param email the email to search for
     * @return Optional containing the user with all relationships loaded
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.categories c LEFT JOIN FETCH u.expenses e " +
           "LEFT JOIN FETCH u.income i LEFT JOIN FETCH u.budgets b WHERE u.email = :email")
    Optional<User> findByEmailWithAllData(@Param("email") String email);
}