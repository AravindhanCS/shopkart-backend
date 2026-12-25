package com.shopkart.backend.product;

import com.shopkart.backend.common.dto.PageResponse;
import com.shopkart.backend.product.dto.ProductRequest;
import com.shopkart.backend.product.dto.ProductResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import jakarta.validation.constraints.NotEmpty;

import java.util.*;

import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * POST /api/v1/products
     * Creates a new product.
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    /**
     * POST /api/v1/products/bulk
     * Creates multiple products in one request.
     * Accepts a JSON array of ProductRequest objects.
     */
    @PostMapping("/bulk")
    public ResponseEntity<List<ProductResponse>> createProducts(
             @RequestBody @NotEmpty(message="product list cannot be empty") List<@Valid ProductRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProducts(requests));
    }

    /**
     * GET /api/v1/products
     * Returns all products. If categoryId query param is provided, filters by
     * category.
     *
     * Examples:
     * GET /api/v1/products -> all products
     * GET /api/v1/products?categoryId=2 -> only products in category 2
     */
    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> getProducts(
            @RequestParam(required = false) @Positive(message="Cateogry ID must be positive") Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "name") Pageable pageable,
            Authentication authentication) {
        return ResponseEntity.ok(productService.searchProducts(categoryId, minPrice, maxPrice, status, search, isAdmin(authentication), pageable));
    }

    /**
     * GET /api/v1/products/{id}
     * Returns a single product by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable @Positive(message="Product ID must be positive") Long id, Authentication authentication) {
        return ResponseEntity.ok(productService.getProductById(id,isAdmin(authentication)));
    }

    /**
     * PUT /api/v1/products/{id}
     * Updates an existing product.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable @Positive(message="Product ID must be positive") Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    /**
     * DELETE /api/v1/products/{id}
     * Deletes a product. Returns 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable @Positive(message="Product ID must be positive") Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ProductResponse> deactivateProduct(@PathVariable @Positive(message="Product ID must be positive") Long id){ 
        return ResponseEntity.ok().body(productService.deactivateProduct(id));
    }

    private boolean isAdmin(Authentication authentication){
        return authentication != null && authentication.getAuthorities().stream().anyMatch(auth->auth.getAuthority().equals("ROLE_ADMIN"));
    }
}
