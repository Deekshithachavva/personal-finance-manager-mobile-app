package com.personalfinance.backend.controllers;

import com.personalfinance.backend.dto.BudgetDto;
import com.personalfinance.backend.security.JwtUtil;
import com.personalfinance.backend.services.BudgetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;
    private final JwtUtil jwtUtil;

    public BudgetController(BudgetService budgetService, JwtUtil jwtUtil) {
        this.budgetService = budgetService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public Page<BudgetDto> getBudgets(HttpServletRequest request,
                                      @PageableDefault(size = 10) Pageable pageable) {
        return budgetService.getBudgetsByUser(getUserIdFromToken(request), pageable);
    }

    @PostMapping
    public ResponseEntity<BudgetDto> createBudget(HttpServletRequest request,
                                                  @Valid @RequestBody BudgetDto budgetDto) {
        normalizeBudgetDto(budgetDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.createBudget(getUserIdFromToken(request), budgetDto));
    }

    private void normalizeBudgetDto(BudgetDto budgetDto) {
        if (budgetDto.getPeriod() == null) {
            budgetDto.setPeriod(BudgetDto.BudgetPeriod.MONTHLY);
        }
        if (budgetDto.getStartDate() == null) {
            budgetDto.setStartDate(LocalDate.now().withDayOfMonth(1));
        }
        if (budgetDto.getEndDate() == null) {
            budgetDto.setEndDate(budgetDto.getStartDate().withDayOfMonth(budgetDto.getStartDate().lengthOfMonth()));
        }
    }

    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtil.extractUserId(authHeader.substring(7));
        }
        throw new IllegalArgumentException("Invalid JWT token");
    }
}
