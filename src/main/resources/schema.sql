-- Personal Finance Analyzer Database Schema
-- MySQL Database Schema for Spring Boot Application

-- Users Table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    currency VARCHAR(3) DEFAULT 'USD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
);

-- Categories Table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type ENUM('EXPENSE', 'INCOME') NOT NULL,
    color VARCHAR(7) DEFAULT '#007bff', -- Hex color code
    icon VARCHAR(50),
    is_default BOOLEAN DEFAULT FALSE,
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type)
);

-- Expenses Table
CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(10,2) NOT NULL,
    description TEXT,
    category_id BIGINT,
    user_id BIGINT NOT NULL,
    date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_recurring BOOLEAN DEFAULT FALSE,
    recurrence_type ENUM('DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY') NULL,
    recurrence_end_date DATE NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_date (date),
    INDEX idx_is_recurring (is_recurring)
);

-- Budgets Table
CREATE TABLE budgets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    period ENUM('WEEKLY', 'MONTHLY', 'YEARLY') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    UNIQUE KEY unique_category_period (user_id, category_id, period, start_date),
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_start_date (start_date),
    INDEX idx_end_date (end_date)
);

-- Income Table
CREATE TABLE income (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(10,2) NOT NULL,
    description TEXT,
    category_id BIGINT,
    user_id BIGINT NOT NULL,
    date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_recurring BOOLEAN DEFAULT FALSE,
    recurrence_type ENUM('DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY') NULL,
    recurrence_end_date DATE NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_date (date),
    INDEX idx_is_recurring (is_recurring)
);

-- Default Categories for Expenses
INSERT INTO categories (name, type, color, icon, is_default, user_id) VALUES
('Food & Dining', 'EXPENSE', '#e74c3c', 'restaurant', TRUE, NULL),
('Transportation', 'EXPENSE', '#3498db', 'directions_car', TRUE, NULL),
('Shopping', 'EXPENSE', '#9b59b6', 'shopping_cart', TRUE, NULL),
('Entertainment', 'EXPENSE', '#f1c40f', 'movie', TRUE, NULL),
('Bills & Utilities', 'EXPENSE', '#2ecc71', 'receipt', TRUE, NULL),
('Healthcare', 'EXPENSE', '#e67e22', 'local_hospital', TRUE, NULL),
('Education', 'EXPENSE', '#16a085', 'school', TRUE, NULL),
('Travel', 'EXPENSE', '#34495e', 'flight', TRUE, NULL),
('Groceries', 'EXPENSE', '#27ae60', 'shopping_basket', TRUE, NULL),
('Other', 'EXPENSE', '#95a5a6', 'more_horiz', TRUE, NULL);

-- Default Categories for Income
INSERT INTO categories (name, type, color, icon, is_default, user_id) VALUES
('Salary', 'INCOME', '#27ae60', 'work', TRUE, NULL),
('Freelance', 'INCOME', '#f39c12', 'computer', TRUE, NULL),
('Investments', 'INCOME', '#9b59b6', 'trending_up', TRUE, NULL),
('Gifts', 'INCOME', '#e74c3c', 'card_giftcard', TRUE, NULL),
('Other Income', 'INCOME', '#95a5a6', 'attach_money', TRUE, NULL);

-- Create indexes for better performance
CREATE INDEX idx_expenses_user_date ON expenses(user_id, date);
CREATE INDEX idx_income_user_date ON income(user_id, date);
CREATE INDEX idx_budgets_user_category ON budgets(user_id, category_id);