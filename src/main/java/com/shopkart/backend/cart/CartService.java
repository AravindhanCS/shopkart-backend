package com.shopkart.backend.cart;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import com.shopkart.backend.cart.dto.*;
import com.shopkart.backend.common.exception.ResourceNotFoundException;
import com.shopkart.backend.product.Product;
import com.shopkart.backend.product.ProductRepository;
import com.shopkart.backend.product.ProductStatus;
import com.shopkart.backend.user.User;
import com.shopkart.backend.user.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class CartService {
    
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    public CartResponse getCart(Long userId){
        return cartRepository.findByUserId(userId)
            .map(this::mapToResponse)
            .orElseGet(() -> CartResponse.builder()
                        .id(null)
                        .userId(userId)
                        .items(List.of())
                        .totalItems(0)
                        .totalAmount(BigDecimal.ZERO)
                        .build());
    }

    @Transactional
    public CartResponse addItem(Long userId, AddToCartRequest request){
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("PRODUCT_NOT_FOUND","Product not found with id: " + request.getProductId()));
        
        if(product.getStatus()!=ProductStatus.ACTIVE){
            throw new IllegalArgumentException("Product is not available for purchase: " + product.getName());
        }

        Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> createCart(userId));

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(),product.getId()).orElse(null);

        if(item!=null){
            item.setQuantity(item.getQuantity()+request.getQuantity());
            cartItemRepository.save(item);
        }
        else{
            item = CartItem.builder()
                    .product(product)
                    .quantity(request.getQuantity())
                    .build();
            cart.addItem(item);
            cartRepository.saveAndFlush(cart);
        }

        return mapToResponse(cart);
    }

    @Transactional
    public CartResponse updateItemQuantity(Long userId, Long itemId, UpdateCartItemRequest request){
        CartItem item = findOwnCartItem(itemId, userId);
        Product product = item.getProduct();
        if(product!=null && product.getStatus()!=ProductStatus.ACTIVE){
            throw new IllegalArgumentException("Product is not available for purchase: "+product.getName());
        }
        item.setQuantity(request.getQuantity());
        cartItemRepository.saveAndFlush(item);
        return mapToResponse(item.getCart());
    }

    @Transactional
    public void removeItem(Long userId, Long itemId){
        CartItem item = findOwnCartItem(itemId, userId);
        cartItemRepository.delete(item);
    }

    @Transactional
    public void clearCart(Long userId){
        cartRepository.findByUserId(userId).ifPresent(cart -> 
            {
                cart.getItems().clear();
                cartRepository.saveAndFlush(cart);
            }
        );
    }

    private CartItem findOwnCartItem(Long itemId, Long userId){
        return cartItemRepository.findByIdAndCartUserId(itemId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("CART_ITEM_NOT_FOUND","Cart item not found with id: "+itemId));
    }

    private Cart createCart(Long userId){
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND","User not found with id: "+userId));
        Cart cart =  Cart.builder()
                .user(user)
                .build();

        return cartRepository.save(cart);
    }

    private CartResponse mapToResponse(Cart cart){
        List<CartItemResponse> itemResponses = cart.getItems().stream().map(this::mapItemToResponse).toList();
        int totalItems = itemResponses.stream().mapToInt(CartItemResponse::getQuantity).sum();
        BigDecimal totalAmount = itemResponses.stream().map(CartItemResponse::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return CartResponse.builder()
            .id(cart.getId())
            .userId(cart.getUser().getId())
            .items(itemResponses)
            .totalItems(totalItems)
            .totalAmount(totalAmount)
            .build();
    }

    private CartItemResponse mapItemToResponse(CartItem item){
        Product product = item.getProduct();
        BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return CartItemResponse.builder()
                .id(item.getId())
                .productId(product.getId())
                .productName(product.getName())
                .productSku(product.getSku())
                .unitPrice(product.getPrice())
                .quantity(item.getQuantity())
                .subtotal(subTotal)
                .build();
    }
    
}
