package com.shopkart.backend.product;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {
    
    private ProductSpecification(){}

    public static Specification<Product> hasCategory(Long categoryId){
        if(categoryId==null) return Specification.unrestricted();
        return (root,query,cb) -> cb.equal(root.get("category").get("id"),categoryId);
    }

    public static Specification<Product> hasMinPrice(BigDecimal minPrice){
        if(minPrice==null) return Specification.unrestricted();
        return (root,query,cb) ->cb.greaterThanOrEqualTo(root.get("price"),minPrice);
    }

    public static Specification<Product> hasMaxPrice(BigDecimal maxPrice){
        if(maxPrice==null) return Specification.unrestricted();
        return (root,query,cb) -> cb.lessThanOrEqualTo(root.get("price"),maxPrice);
    }

    public static Specification<Product> hasStatus(ProductStatus status){
        if(status==null) return Specification.unrestricted();
        return (root,query,cb) -> cb.equal(root.get("status"),status);
    }

    public static Specification<Product> matchesSearch(String search){
        if(search==null || search.isBlank()) return Specification.unrestricted();
        String pattern = "%"+search.trim().toLowerCase()+"%";
        return (root,query,cb) -> cb.or(
            cb.like(cb.lower(root.get("name")),pattern),
            cb.like(cb.lower(root.get("description")),pattern),
            cb.like(cb.lower(root.get("sku")),pattern)
        );
    }
}
