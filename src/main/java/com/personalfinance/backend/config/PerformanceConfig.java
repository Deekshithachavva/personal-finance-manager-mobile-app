package com.personalfinance.backend.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.CacheManager;

/**
 * Configuration for performance optimization including caching and query optimization.
 */
@Configuration
@EnableCaching
public class PerformanceConfig {

    /**
     * Configures cache manager for application-level caching.
     * 
     * @return CacheManager instance
     */
    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager(
            "userCache", 
            "categoryCache", 
            "expenseCache", 
            "budgetCache",
            "analyticsCache",
            "aiInsightsCache"
        );
        
        // Configure cache settings
        cacheManager.setAllowNullValues(false);
        
        return cacheManager;
    }

    /**
     * Database query optimization hints and configurations.
     * This would typically be configured in application.properties,
     * but we're providing programmatic configuration here.
     */
    public static class QueryOptimization {
        
        // Maximum number of results for unbounded queries
        public static final int MAX_QUERY_RESULTS = 1000;
        
        // Default fetch size for large result sets
        public static final int DEFAULT_FETCH_SIZE = 100;
        
        // Timeout for long-running queries (in milliseconds)
        public static final int QUERY_TIMEOUT_MS = 30000;
        
        // Batch size for bulk operations
        public static final int BATCH_SIZE = 50;
    }

    /**
     * Pagination constants for consistent pagination across the application.
     */
    public static class PaginationConstants {
        
        // Default page size for expense queries
        public static final int EXPENSE_PAGE_SIZE = 50;
        
        // Default page size for budget queries
        public static final int BUDGET_PAGE_SIZE = 20;
        
        // Default page size for analytics queries
        public static final int ANALYTICS_PAGE_SIZE = 10;
        
        // Maximum page size to prevent memory issues
        public static final int MAX_PAGE_SIZE = 200;
        
        // Default number of months to analyze in analytics
        public static final int DEFAULT_ANALYSIS_MONTHS = 12;
    }

    /**
     * Cache configuration for different entity types.
     */
    public static class CacheConfig {
        
        // Cache timeout for user data (in seconds)
        public static final int USER_CACHE_TIMEOUT = 300; // 5 minutes
        
        // Cache timeout for category data (in seconds)
        public static final int CATEGORY_CACHE_TIMEOUT = 600; // 10 minutes
        
        // Cache timeout for expense data (in seconds)
        public static final int EXPENSE_CACHE_TIMEOUT = 180; // 3 minutes
        
        // Cache timeout for budget data (in seconds)
        public static final int BUDGET_CACHE_TIMEOUT = 300; // 5 minutes
        
        // Cache timeout for analytics data (in seconds)
        public static final int ANALYTICS_CACHE_TIMEOUT = 600; // 10 minutes
        
        // Cache timeout for AI insights (in seconds)
        public static final int AI_INSIGHTS_CACHE_TIMEOUT = 900; // 15 minutes
    }

    /**
     * Database connection pool optimization settings.
     */
    public static class ConnectionPoolConfig {
        
        // Maximum number of active connections
        public static final int MAX_POOL_SIZE = 20;
        
        // Minimum number of idle connections
        public static final int MIN_IDLE_CONNECTIONS = 5;
        
        // Maximum time to wait for a connection (in milliseconds)
        public static final int CONNECTION_TIMEOUT_MS = 30000;
        
        // Maximum time a connection can remain idle (in milliseconds)
        public static final int IDLE_TIMEOUT_MS = 600000; // 10 minutes
        
        // Maximum lifetime of a connection (in milliseconds)
        public static final int MAX_LIFETIME_MS = 1800000; // 30 minutes
    }

    /**
     * Application-level performance monitoring and metrics.
     */
    public static class PerformanceMonitoring {
        
        // Enable performance logging
        public static final boolean ENABLE_PERFORMANCE_LOGGING = true;
        
        // Threshold for slow query logging (in milliseconds)
        public static final long SLOW_QUERY_THRESHOLD_MS = 1000;
        
        // Enable detailed metrics collection
        public static final boolean ENABLE_METRICS = true;
        
        // Metrics collection interval (in milliseconds)
        public static final long METRICS_INTERVAL_MS = 60000; // 1 minute
    }
}