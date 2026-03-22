package com.personalfinance.backend.services.impl;

import com.personalfinance.backend.entities.Income;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.repositories.IncomeRepository;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.services.IncomeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

@Service
public class IncomeServiceImpl implements IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    public IncomeServiceImpl(IncomeRepository incomeRepository, UserRepository userRepository) {
        this.incomeRepository = incomeRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Income> getIncomesByUserId(Long userId, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return incomeRepository.findByUserAndDateBetween(user, startDate, endDate, Pageable.unpaged()).getContent();
    }
}
