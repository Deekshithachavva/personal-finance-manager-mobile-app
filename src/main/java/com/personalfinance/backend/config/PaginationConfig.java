package com.personalfinance.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuration for pagination and performance optimization.
 */
@Configuration
public class PaginationConfig implements WebMvcConfigurer {

    // Default pagination settings
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int DEFAULT_PAGE = 0;

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        PageableHandlerMethodArgumentResolver pageableResolver = new PageableHandlerMethodArgumentResolver();
        
        // Set maximum page size to prevent abuse
        pageableResolver.setMaxPageSize(MAX_PAGE_SIZE);
        
        // Set default sort direction
        pageableResolver.setFallbackPageable(PageRequest.of(DEFAULT_PAGE, DEFAULT_PAGE_SIZE, Sort.Direction.DESC, "date"));
        
        resolvers.add(pageableResolver);
    }

    /**
     * Creates a default page request for repositories.
     * 
     * @param page Page number
     * @param size Page size
     * @return PageRequest with validation
     */
    public static PageRequest createPageRequest(int page, int size) {
        // Validate page size
        int validatedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        
        // Validate page number
        int validatedPage = Math.max(page, 0);
        
        return PageRequest.of(validatedPage, validatedSize);
    }

    /**
     * Creates a default page request with sorting.
     * 
     * @param page Page number
     * @param size Page size
     * @param sortBy Sort field
     * @param direction Sort direction
     * @return PageRequest with sorting
     */
    public static PageRequest createPageRequest(int page, int size, String sortBy, Sort.Direction direction) {
        PageRequest pageRequest = createPageRequest(page, size);
        return PageRequest.of(pageRequest.getPageNumber(), pageRequest.getPageSize(), direction, sortBy);
    }
}
