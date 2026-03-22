package com.personalfinance.backend.services;

import com.personalfinance.backend.entities.Income;

import java.time.LocalDate;
import java.util.List;

public interface IncomeService {
    List<Income> getIncomesByUserId(Long userId, LocalDate startDate, LocalDate endDate);
}
