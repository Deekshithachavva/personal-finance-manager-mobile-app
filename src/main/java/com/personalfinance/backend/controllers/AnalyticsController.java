package com.personalfinance.backend.controllers;

import com.personalfinance.backend.dto.AnalyticsDto;
import com.personalfinance.backend.security.JwtUtil;
import com.personalfinance.backend.services.AnalyticsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final JwtUtil jwtUtil;

    public AnalyticsController(AnalyticsService analyticsService, JwtUtil jwtUtil) {
        this.analyticsService = analyticsService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/expense-summary")
    public AnalyticsDto.ExpenseSummary getExpenseSummary(HttpServletRequest request,
                                                         @RequestParam String startDate,
                                                         @RequestParam String endDate) {
        return analyticsService.getExpenseSummary(
                getUserIdFromToken(request),
                toLocalDate(startDate),
                toLocalDate(endDate)
        );
    }

    @GetMapping("/category-breakdown")
    public List<AnalyticsDto.CategoryBreakdown> getCategoryBreakdown(HttpServletRequest request,
                                                                     @RequestParam String startDate,
                                                                     @RequestParam String endDate) {
        return analyticsService.getCategoryBreakdown(
                getUserIdFromToken(request),
                toLocalDate(startDate),
                toLocalDate(endDate)
        );
    }

    @GetMapping("/monthly-trends")
    public List<?> getMonthlyTrends(HttpServletRequest request,
                                    @RequestParam(defaultValue = "6") int months) {
        return analyticsService.getMonthlyTrends(getUserIdFromToken(request), months);
    }

    @GetMapping("/spending-insights")
    public AnalyticsDto.SpendingInsights getSpendingInsights(HttpServletRequest request,
                                                             @RequestParam String startDate,
                                                             @RequestParam String endDate) {
        return analyticsService.getSpendingInsights(
                getUserIdFromToken(request),
                toLocalDate(startDate),
                toLocalDate(endDate)
        );
    }

    private LocalDate toLocalDate(String value) {
        return LocalDate.parse(value.substring(0, 10));
    }

    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtil.extractUserId(authHeader.substring(7));
        }
        throw new IllegalArgumentException("Invalid JWT token");
    }
}
