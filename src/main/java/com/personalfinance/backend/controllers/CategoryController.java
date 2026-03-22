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

    private static final List<DefaultCategorySeed> DEFAULT_EXPENSE_CATEGORIES = List.of(
            new DefaultCategorySeed("Bills & Utilities", "#2ecc71", "receipt"),
            new DefaultCategorySeed("Education", "#16a085", "school"),
            new DefaultCategorySeed("Entertainment", "#f1c40f", "movie"),
            new DefaultCategorySeed("Food & Dining", "#e74c3c", "restaurant"),
            new DefaultCategorySeed("Groceries", "#27ae60", "shopping_basket"),
            new DefaultCategorySeed("Healthcare", "#e67e22", "local_hospital"),
            new DefaultCategorySeed("Other", "#95a5a6", "more_horiz"),
            new DefaultCategorySeed("Shopping", "#9b59b6", "shopping_cart"),
            new DefaultCategorySeed("Transportation", "#3498db", "directions_car"),
            new DefaultCategorySeed("Travel", "#34495e", "flight")
    );

    private static final List<DefaultCategorySeed> DEFAULT_INCOME_CATEGORIES = List.of(
            new DefaultCategorySeed("Freelance", "#f39c12", "computer"),
            new DefaultCategorySeed("Gifts", "#e74c3c", "card_giftcard"),
            new DefaultCategorySeed("Investments", "#9b59b6", "trending_up"),
            new DefaultCategorySeed("Other Income", "#95a5a6", "attach_money"),
            new DefaultCategorySeed("Salary", "#27ae60", "work")
    );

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
        ensureDefaultCategories(type);
        return categoryRepository.findByUserOrDefault(user, type).stream()
                .map(this::toDto)
                .toList();
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(HttpServletRequest request,
                                                      @Valid @RequestBody CategoryDto categoryDto) {
        User user = getCurrentUser(request);
        Category.CategoryType type = categoryDto.getType() != null
                ? categoryDto.getType()
                : Category.CategoryType.EXPENSE;

        Category category = new Category();
        category.setName(categoryDto.getName().trim());
        category.setType(type);
        category.setColor(isBlank(categoryDto.getColor()) ? "#14b8a6" : categoryDto.getColor().trim());
        category.setIcon(isBlank(categoryDto.getIcon()) ? "category" : categoryDto.getIcon().trim());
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

    private void ensureDefaultCategories(Category.CategoryType type) {
        for (DefaultCategorySeed seed : getDefaultSeeds(type)) {
            if (categoryRepository.existsByNameAndUserIsNullAndType(seed.name(), type)) {
                continue;
            }

            Category category = new Category();
            category.setName(seed.name());
            category.setType(type);
            category.setColor(seed.color());
            category.setIcon(seed.icon());
            category.setDefault(true);
            category.setUser(null);
            categoryRepository.save(category);
        }
    }

    private List<DefaultCategorySeed> getDefaultSeeds(Category.CategoryType type) {
        return type == Category.CategoryType.INCOME
                ? DEFAULT_INCOME_CATEGORIES
                : DEFAULT_EXPENSE_CATEGORIES;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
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

    private record DefaultCategorySeed(String name, String color, String icon) {
    }
}
