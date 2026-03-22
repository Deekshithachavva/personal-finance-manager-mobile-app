package com.personalfinance.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Personal Finance Backend
 * 
 * This is the entry point for the Spring Boot application
 * that provides REST APIs for personal finance management.
 */
@SpringBootApplication
public class PersonalFinanceBackendApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(PersonalFinanceBackendApplication.class, args);
    }
}