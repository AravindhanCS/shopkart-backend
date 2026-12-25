package com.shopkart.backend.product.dto;

import com.shopkart.backend.product.ProductStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @NotBlank(message="sku should not be blank")
    @Size(max=50, message="sku must not exceed 50 characters")
    private String sku;

    @NotBlank(message = "Product name cannot be blank")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    private String name;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    // Optional: defaults to ACTIVE in the entity
    private ProductStatus status;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
}
