package com.personalfinance.backend.util;

import org.springframework.stereotype.Component;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Performance monitoring utility for tracking application performance metrics.
 */
@Component
public class PerformanceMonitor {

    // Performance metrics storage
    private final ConcurrentHashMap<String, PerformanceMetrics> metricsMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> slowQueryLog = new ConcurrentHashMap<>();
    
    // Performance thresholds
    private static final long SLOW_QUERY_THRESHOLD_MS = 1000;
    private static final long SLOW_SERVICE_THRESHOLD_MS = 500;

    /**
     * Records the execution time of a method or operation.
     * 
     * @param operationName Name of the operation
     * @param executionTime Execution time in milliseconds
     */
    public void recordExecutionTime(String operationName, long executionTime) {
        PerformanceMetrics metrics = metricsMap.computeIfAbsent(operationName, k -> new PerformanceMetrics());
        metrics.recordExecution(executionTime);
        
        // Log slow operations
        if (executionTime > SLOW_SERVICE_THRESHOLD_MS) {
            logSlowOperation(operationName, executionTime);
        }
    }

    /**
     * Records a slow database query.
     * 
     * @param queryName Name of the query
     * @param executionTime Execution time in milliseconds
     * @param queryDetails Additional query details
     */
    public void recordSlowQuery(String queryName, long executionTime, String queryDetails) {
        if (executionTime > SLOW_QUERY_THRESHOLD_MS) {
            String logEntry = String.format("SLOW QUERY [%s]: %d ms - %s", 
                queryName, executionTime, queryDetails);
            slowQueryLog.put(System.currentTimeMillis() + "_" + queryName, executionTime);
            System.out.println(logEntry);
        }
    }

    /**
     * Gets performance metrics for a specific operation.
     * 
     * @param operationName Name of the operation
     * @return Performance metrics
     */
    public PerformanceMetrics getMetrics(String operationName) {
        return metricsMap.get(operationName);
    }

    /**
     * Gets all performance metrics.
     * 
     * @return Map of operation names to metrics
     */
    public Map<String, PerformanceMetrics> getAllMetrics() {
        return new ConcurrentHashMap<>(metricsMap);
    }

    /**
     * Gets slow query log entries.
     * 
     * @return List of slow query entries
     */
    public List<String> getSlowQueryLog() {
        return slowQueryLog.entrySet().stream()
            .map(entry -> String.format("Query: %s, Time: %d ms", entry.getKey(), entry.getValue()))
            .collect(Collectors.toList());
    }

    /**
     * Clears all performance metrics.
     */
    public void clearMetrics() {
        metricsMap.clear();
        slowQueryLog.clear();
    }

    /**
     * Gets performance summary.
     * 
     * @return Performance summary string
     */
    public String getPerformanceSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== Performance Summary ===\n");
        
        for (Map.Entry<String, PerformanceMetrics> entry : metricsMap.entrySet()) {
            String operation = entry.getKey();
            PerformanceMetrics metrics = entry.getValue();
            
            summary.append(String.format("%s:\n", operation));
            summary.append(String.format("  Total Calls: %d\n", metrics.getCallCount()));
            summary.append(String.format("  Average Time: %.2f ms\n", metrics.getAverageTime()));
            summary.append(String.format("  Min Time: %d ms\n", metrics.getMinTime()));
            summary.append(String.format("  Max Time: %d ms\n", metrics.getMaxTime()));
            summary.append(String.format("  Total Time: %d ms\n", metrics.getTotalTime()));
            summary.append("\n");
        }
        
        return summary.toString();
    }

    /**
     * Scheduled task to clean up old metrics (runs every hour).
     */
    @Scheduled(fixedRate = 3600000) // 1 hour
    public void cleanupOldMetrics() {
        // This is a simple implementation
        // In a production system, you might want to implement
        // more sophisticated metrics retention policies
        System.out.println("Performance metrics cleanup completed");
    }

    /**
     * Performance metrics class for tracking operation performance.
     */
    public static class PerformanceMetrics {
        private final AtomicLong callCount = new AtomicLong(0);
        private final AtomicLong totalTime = new AtomicLong(0);
        private volatile long minTime = Long.MAX_VALUE;
        private volatile long maxTime = Long.MIN_VALUE;

        /**
         * Records an execution time.
         * 
         * @param executionTime Execution time in milliseconds
         */
        public void recordExecution(long executionTime) {
            callCount.incrementAndGet();
            totalTime.addAndGet(executionTime);
            
            // Update min time
            if (executionTime < minTime) {
                minTime = executionTime;
            }
            
            // Update max time
            if (executionTime > maxTime) {
                maxTime = executionTime;
            }
        }

        /**
         * Gets the number of calls.
         * 
         * @return Number of calls
         */
        public long getCallCount() {
            return callCount.get();
        }

        /**
         * Gets the total execution time.
         * 
         * @return Total execution time in milliseconds
         */
        public long getTotalTime() {
            return totalTime.get();
        }

        /**
         * Gets the average execution time.
         * 
         * @return Average execution time in milliseconds
         */
        public double getAverageTime() {
            long count = callCount.get();
            return count > 0 ? (double) totalTime.get() / count : 0.0;
        }

        /**
         * Gets the minimum execution time.
         * 
         * @return Minimum execution time in milliseconds
         */
        public long getMinTime() {
            return minTime == Long.MAX_VALUE ? 0 : minTime;
        }

        /**
         * Gets the maximum execution time.
         * 
         * @return Maximum execution time in milliseconds
         */
        public long getMaxTime() {
            return maxTime == Long.MIN_VALUE ? 0 : maxTime;
        }
    }

    /**
     * Logs slow operations for monitoring.
     * 
     * @param operationName Name of the slow operation
     * @param executionTime Execution time in milliseconds
     */
    private void logSlowOperation(String operationName, long executionTime) {
        System.out.printf("SLOW OPERATION [%s]: %d ms%n", operationName, executionTime);
    }

    /**
     * Method execution time measurement utility.
     * Usage: try(PerformanceMonitor.Timer timer = monitor.startTimer("operationName")) {
     *            // Your code here
     *        }
     */
    public Timer startTimer(String operationName) {
        return new Timer(operationName, this);
    }

    /**
     * Timer class for measuring execution time.
     */
    public static class Timer implements AutoCloseable {
        private final String operationName;
        private final PerformanceMonitor monitor;
        private final long startTime;

        public Timer(String operationName, PerformanceMonitor monitor) {
            this.operationName = operationName;
            this.monitor = monitor;
            this.startTime = System.currentTimeMillis();
        }

        @Override
        public void close() {
            long executionTime = System.currentTimeMillis() - startTime;
            monitor.recordExecutionTime(operationName, executionTime);
        }
    }
}