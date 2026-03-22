package com.personalfinance.backend.controllers;

import com.personalfinance.backend.dto.CategoryDto;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public CategoryController(CategoryRepository categoryRepository, UserRepository userRepository, JwtUtil jwtUtil) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public List<CategoryDto> getCategories(HttpServletRequest request,
                                           @RequestParam(defaultValue = "EXPENSE") Category.CategoryType type) {
        User user = getCurrentUser(request);
        return categoryRepository.findByUserOrDefault(user, type).stream()
                .map(this::toDto)
                .toList();
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(HttpServletRequest request,
                                                      @Valid @RequestBody CategoryDto categoryDto) {
        User user = getCurrentUser(request);

        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setType(categoryDto.getType() != null ? categoryDto.getType() : Category.CategoryType.EXPENSE);
        category.setColor(categoryDto.getColor());
        category.setIcon(categoryDto.getIcon());
        category.setDefault(false);
        category.setUser(user);

        Category saved = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    private User getCurrentUser(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtil.extractUserId(authHeader.substring(7));
        }
        throw new IllegalArgumentException("Invalid JWT token");
    }

    private CategoryDto toDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setType(category.getType());
        dto.setColor(category.getColor());
        dto.setIcon(category.getIcon());
        dto.setDescription(null);
        dto.setDefault(category.isDefault());
        dto.setUserId(category.getUser() != null ? category.getUser().getId() : null);
        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getCreatedAt() != null ? category.getCreatedAt() : LocalDateTime.now());
        return dto;
    }
}
