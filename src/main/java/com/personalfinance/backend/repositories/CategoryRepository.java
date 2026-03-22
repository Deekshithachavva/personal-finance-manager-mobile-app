package com.personalfinance.backend.repositories;

import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Category.CategoryType;
import com.personalfinance.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Category entity
 * 
 * Provides database access methods for category management including
 * default categories, user-specific categories, and category lookups.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Find categories by user
     * 
     * @param user the user to find categories for
     * @return list of categories belonging to the user
     */
    List<Category> findByUser(User user);

    long deleteByUser(User user);

    @Query("SELECT c FROM Category c WHERE c.user.id = :userId")
    List<Category> findByUser(@Param("userId") Long userId);
    
    /**
     * Find categories by user and type
     * 
     * @param user the user to find categories for
     * @param type the category type (EXPENSE or INCOME)
     * @return list of categories of the specified type for the user
     */
    List<Category> findByUserAndType(User user, CategoryType type);
    
    /**
     * Find default categories (not associated with any user)
     * 
     * @param type the category type (EXPENSE or INCOME)
     * @return list of default categories of the specified type
     */
    List<Category> findByUserIsNullAndType(CategoryType type);
    
    /**
     * Find categories by user, including default categories
     * 
     * @param user the user to find categories for
     * @param type the category type (EXPENSE or INCOME)
     * @return list of user-specific categories plus default categories of the specified type
     */
    @Query("SELECT c FROM Category c WHERE c.type = :type AND (c.user = :user OR c.user IS NULL) ORDER BY c.name ASC")
    List<Category> findByUserOrDefault(@Param("user") User user, @Param("type") CategoryType type);
    
    /**
     * Find category by name and user
     * 
     * @param name the category name
     * @param user the user who owns the category
     * @return Optional containing the category if found
     */
    Optional<Category> findByNameAndUser(String name, User user);

    Optional<Category> findFirstByName(String name);
    
    /**
     * Find category by name, user, and type
     * 
     * @param name the category name
     * @param user the user who owns the category
     * @param type the category type
     * @return Optional containing the category if found
     */
    Optional<Category> findByNameAndUserAndType(String name, User user, CategoryType type);

    boolean existsByNameAndUserIsNullAndType(String name, CategoryType type);
    
    /**
     * Check if category name exists for user
     * 
     * @param name the category name to check
     * @param user the user to check for
     * @return true if category name exists for the user, false otherwise
     */
    boolean existsByNameAndUser(String name, User user);
    
    /**
     * Find default category by name and type
     * 
     * @param name the category name
     * @param type the category type
     * @return Optional containing the default category if found
     */
    Optional<Category> findByNameAndUserIsNullAndType(String name, CategoryType type);

    default Category findByName(String name) {
        return findFirstByName(name).orElse(null);
    }
}
