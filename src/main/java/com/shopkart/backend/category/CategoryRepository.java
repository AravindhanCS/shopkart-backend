package com.shopkart.backend.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Checks if a category with the specified name already exists.
     * Used to prevent duplicate category names before creating or updating.
     */
    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);

    /**
     * Finds a category by its name, wrapped in Optional to handle not-found cases safely.
     */
    Optional<Category> findByName(String name);
}
