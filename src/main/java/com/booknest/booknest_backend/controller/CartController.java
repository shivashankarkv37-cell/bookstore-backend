package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.dto.AddToCartRequest;
import com.booknest.booknest_backend.dto.CartItemResponse;
import com.booknest.booknest_backend.dto.CartResponse;
import com.booknest.booknest_backend.dto.UpdateCartRequest;
import com.booknest.booknest_backend.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // GET CART
    @GetMapping("/user/{userId}")
    public ResponseEntity<CartResponse> getCart(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                cartService.getCart(userId)
        );
    }

    // ADD BOOK
    @PostMapping("/user/{userId}/book/{bookId}")
    public ResponseEntity<CartItemResponse> addToCart(
            @PathVariable Long userId,
            @PathVariable Long bookId,
            @Valid @RequestBody AddToCartRequest request) {

        return ResponseEntity.ok(
                cartService.addToCart(
                        userId,
                        bookId,
                        request
                )
        );
    }

    // UPDATE QUANTITY
    @PutMapping("/user/{userId}/book/{bookId}")
    public ResponseEntity<CartItemResponse> updateQuantity(
            @PathVariable Long userId,
            @PathVariable Long bookId,
            @Valid @RequestBody UpdateCartRequest request) {

        return ResponseEntity.ok(
                cartService.updateQuantity(
                        userId,
                        bookId,
                        request
                )
        );
    }

    // REMOVE BOOK
    @DeleteMapping("/user/{userId}/book/{bookId}")
    public ResponseEntity<Void> removeFromCart(
            @PathVariable Long userId,
            @PathVariable Long bookId) {

        cartService.removeFromCart(
                userId,
                bookId
        );

        return ResponseEntity.noContent().build();
    }

    // CLEAR CART
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> clearCart(
            @PathVariable Long userId) {

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }
}