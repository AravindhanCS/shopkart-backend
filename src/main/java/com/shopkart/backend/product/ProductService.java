package com.shopkart.backend.product;

import com.shopkart.backend.category.Category;
import com.shopkart.backend.category.CategoryRepository;
import com.shopkart.backend.common.dto.PageResponse;
import com.shopkart.backend.common.exception.DuplicateResourceException;
import com.shopkart.backend.common.exception.ResourceNotFoundException;
import com.shopkart.backend.product.dto.ProductRequest;
import com.shopkart.backend.product.dto.ProductResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id","name","price","createdAt");
        /**
     * Create a new product under a valid category.
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = buildNewProduct(request);
        Product savedProduct = productRepository.save(product);
        return mapToResponse(savedProduct);
    }

    /**
     * Create multiple products in one request.
     * All products are validated, built, and saved in a single transaction.
     */
    @Transactional
    public List<ProductResponse> createProducts(List<ProductRequest> requests) {
        Set<String> seenSku = new HashSet<>();
        Set<String> seenNameCategoryKey = new HashSet<>();

        List<Product> products = requests.stream().map(request -> {
            String normalizedSku = request.getSku().toLowerCase();
            if (!seenSku.add(normalizedSku)) {
                throw new DuplicateResourceException("Duplicate SKU '" + request.getSku() + "' found in bulk request");
            }
            String nameCategoryKey = request.getName().toLowerCase() + "::" + request.getCategoryId();
            if (!seenNameCategoryKey.add(nameCategoryKey)) {
                throw new DuplicateResourceException("Duplicate product '" + request.getName() + "' in category "
                        + request.getCategoryId() + " found in bulk request");
            }
            return buildNewProduct(request);
        }).toList();

        // Save all products in one single database transaction
        List<Product> savedProducts = productRepository.saveAll(products);
        return savedProducts.stream().map(this::mapToResponse).toList();
    }

    public PageResponse<ProductResponse> searchProducts( 
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        ProductStatus status,
        String search,
        boolean isAdmin,
        Pageable pageable
    ){
        validateSort(pageable);
        validatePriceRange(minPrice,maxPrice);

        if(categoryId!=null && !categoryRepository.existsById(categoryId)){
            throw new ResourceNotFoundException("CATEGORY_NOT_FOUND","Category not found with id: "+categoryId);
        }

        ProductStatus effectiveStatus = isAdmin?status:ProductStatus.ACTIVE;

        Specification<Product> spec = Specification.allOf(
            ProductSpecification.hasCategory(categoryId),
            ProductSpecification.hasMinPrice(minPrice),
            ProductSpecification.hasMaxPrice(maxPrice),
            ProductSpecification.hasStatus(effectiveStatus),
            ProductSpecification.matchesSearch(search)
        );

        Page<Product> page = productRepository.findAll(spec,pageable);
        return buildPageResponse(page);
    } 
    
    /**
     * Get a single product by ID.
     */
    public ProductResponse getProductById(Long id, boolean isAdmin) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PRODUCT_NOT_FOUND","Product not found with id: " + id));
        if (!isAdmin && product.getStatus() != ProductStatus.ACTIVE) {
            throw new ResourceNotFoundException("PRODUCT_NOT_FOUND","Product not found with id: " + id);
        }
        return mapToResponse(product);
    }

    @Transactional
    public ProductResponse deactivateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PRODUCT_NOT_FOUND","Product not found with id: " + id));
        product.setStatus(ProductStatus.INACTIVE);
        return mapToResponse(productRepository.save(product));
    }

    /**
     * Update an existing product.
     */
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PRODUCT_NOT_FOUND","Product not found with id: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("CATEGORY_NOT_FOUND",
                        "Category not found with id: " + request.getCategoryId()));

        if (!product.getSku().equalsIgnoreCase(request.getSku())
                && productRepository.existsBySkuIgnoreCase(request.getSku())) {
            throw new DuplicateResourceException("Product with SKU '" + request.getSku() + "' already exists");
        }

        boolean nameOrCategoryChanged = !product.getName().equalsIgnoreCase(request.getName())
                || !product.getCategory().getId().equals(request.getCategoryId());
        if (nameOrCategoryChanged
                && productRepository.existsByNameIgnoreCaseAndCategory_Id(request.getName(), request.getCategoryId())) {
            throw new DuplicateResourceException("Product '" + request.getName() + "' already exists in this category");
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSku(request.getSku());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(category);
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }

        return mapToResponse(productRepository.save(product));
    }

    /**
     * Delete a product by ID.
     */
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("PRODUCT_NOT_FOUND","Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    private Product buildNewProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("CATEGORY_NOT_FOUND","Category not found with id: " + request.getCategoryId()));

        if (productRepository.existsBySkuIgnoreCase(request.getSku())) {
            throw new DuplicateResourceException("Product with sku '" + request.getSku() + "' already exists");
        }

        if (productRepository.existsByNameIgnoreCaseAndCategory_Id(request.getName(), request.getCategoryId())) {
            throw new DuplicateResourceException("Product '" + request.getName() + "' already exists in this category");
        }

        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .sku(request.getSku())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .status(request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE)
                .category(category)
                .build();
    }

    /**
     * Map Product entity to ProductResponse DTO.
     * Note: category.getName() is safe here because we are inside
     * a @Transactional context — the LAZY proxy is still active.
     */
    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .sku(product.getSku())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .status(product.getStatus())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private PageResponse<ProductResponse> buildPageResponse(Page<Product> page) {
        return PageResponse.<ProductResponse>builder()
                .content(page.getContent().stream().map(this::mapToResponse).toList())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private void validateSort(Pageable pageable){
        for(Sort.Order order: pageable.getSort()){
            if(!ALLOWED_SORT_FIELDS.contains(order.getProperty())){
                throw new IllegalArgumentException( "Invalid sort field '" + order.getProperty() + "'. Allowed fields: " + ALLOWED_SORT_FIELDS);
            }
        }
    }

    private void validatePriceRange(BigDecimal minPrice, BigDecimal maxPrice){
        if(minPrice!=null && minPrice.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("minPrice cannot be negative");
        }
        if(maxPrice!=null && maxPrice.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("maxPrice cannot be negative");
        }
        if(minPrice!=null && maxPrice!=null && minPrice.compareTo(maxPrice)>0){
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }
    }
}

