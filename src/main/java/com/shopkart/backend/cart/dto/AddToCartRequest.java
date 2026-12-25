package com.shopkart.backend.cart.dto;


import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddToCartRequest {
    @NotNull(message="Product Id is required")
    @Positive(message = "Product Id must be positive")
    private Long productId;

    @NotNull(message="Quantity is required")
    @Min(value=1, message="Quantity must be at least 1")
    private Integer quantity;
}
