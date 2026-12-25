package com.shopkart.backend.cart;

import com.shopkart.backend.cart.dto.UpdateCartItemRequest;
import jakarta.validation.constraints.Positive;
import com.shopkart.backend.cart.dto.AddToCartRequest;
import com.shopkart.backend.cart.dto.CartResponse;
import com.shopkart.backend.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal User currentUser){
        return ResponseEntity.ok(cartService.getCart(currentUser.getId()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
        @AuthenticationPrincipal User currentUser,
        @Valid @RequestBody AddToCartRequest request){
            return ResponseEntity.status(HttpStatus.CREATED).body(cartService.addItem(currentUser.getId(), request));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "Cart item Id must be positive") Long itemId,
        @Valid @RequestBody UpdateCartItemRequest request
    ){
        return ResponseEntity.ok(cartService.updateItemQuantity(currentUser.getId(), itemId, request));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeItem(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "Cart item Id must be positive") Long itemId
    ){
        cartService.removeItem(currentUser.getId(), itemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal User currentuser){
        cartService.clearCart(currentuser.getId());
        return ResponseEntity.noContent().build();
    }
}
