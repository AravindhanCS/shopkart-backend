package com.shopkart.backend.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /**
     * Find all products belonging to a specific category.
     * The underscore in Category_Id navigates the @ManyToOne relationship
     * to check the 'id' field of the related Category object.
     */
    List<Product> findByCategory_Id(Long categoryId);

    /**
     * Check if a product with the same name already exists within a given category.
     * Prevents duplicate product names inside the same category.
     */
    boolean existsByNameAndCategory_Id(String name, Long categoryId);

    Page<Product> findByCategory_Id(Long categoryId, Pageable pageable);

    boolean existsByCategory_Id(Long categoryId);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsByNameIgnoreCaseAndCategory_Id(String name, Long categoryId);

    Page<Product> findByStatus(ProductStatus status, Pageable page);

    Page<Product> findByCategoryIdAndStatus(Long categoryId, ProductStatus status, Pageable page);


}
