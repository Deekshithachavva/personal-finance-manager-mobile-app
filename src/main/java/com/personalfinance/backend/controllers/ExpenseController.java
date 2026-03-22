package com.personalfinance.backend.controllers;

import com.personalfinance.backend.dto.ExpenseDto;
import com.personalfinance.backend.security.JwtUtil;
import com.personalfinance.backend.services.ExpenseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final JwtUtil jwtUtil;

    public ExpenseController(ExpenseService expenseService, JwtUtil jwtUtil) {
        this.expenseService = expenseService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public Page<ExpenseDto> getExpenses(HttpServletRequest request,
                                        @PageableDefault(size = 10) Pageable pageable) {
        return expenseService.getExpensesByUser(getUserIdFromToken(request), pageable);
    }

    @GetMapping("/category/{categoryId}")
    public Page<ExpenseDto> getExpensesByCategory(HttpServletRequest request,
                                                  @PathVariable Long categoryId,
                                                  @PageableDefault(size = 10) Pageable pageable) {
        return expenseService.getExpensesByUserAndCategory(getUserIdFromToken(request), categoryId, pageable);
    }

    @GetMapping("/date-range")
    public Page<ExpenseDto> getExpensesByDateRange(HttpServletRequest request,
                                                   @RequestParam String startDate,
                                                   @RequestParam String endDate,
                                                   @PageableDefault(size = 10) Pageable pageable) {
        return expenseService.getExpensesByUserAndDateRange(
                getUserIdFromToken(request),
                toLocalDate(startDate),
                toLocalDate(endDate),
                pageable
        );
    }

    @PostMapping
    public ResponseEntity<ExpenseDto> createExpense(HttpServletRequest request,
                                                    @Valid @RequestBody ExpenseDto expenseDto) {
        normalizeExpenseDto(expenseDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(getUserIdFromToken(request), expenseDto));
    }

    @PutMapping("/{expenseId}")
    public ExpenseDto updateExpense(HttpServletRequest request,
                                    @PathVariable Long expenseId,
                                    @Valid @RequestBody ExpenseDto expenseDto) {
        normalizeExpenseDto(expenseDto);
        return expenseService.updateExpense(getUserIdFromToken(request), expenseId, expenseDto);
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(HttpServletRequest request, @PathVariable Long expenseId) {
        expenseService.deleteExpense(getUserIdFromToken(request), expenseId);
        return ResponseEntity.noContent().build();
    }

    private void normalizeExpenseDto(ExpenseDto expenseDto) {
        if (expenseDto.getDate() == null) {
            expenseDto.setDate(LocalDate.now());
        }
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
