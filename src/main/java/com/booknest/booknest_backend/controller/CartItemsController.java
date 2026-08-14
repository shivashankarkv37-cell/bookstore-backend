package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.entity.CartItems;
import com.booknest.booknest_backend.service.CartItemsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart-items")
public class CartItemsController {

    private final CartItemsService cartItemsService;

    public CartItemsController(CartItemsService cartItemsService) {
        this.cartItemsService = cartItemsService;
    }

    @PostMapping
    public CartItems saveCartItem(@RequestBody CartItems cartItem) {
        return cartItemsService.saveCartItem(cartItem);
    }

    @GetMapping
    public List<CartItems> getAllCartItems() {
        return cartItemsService.getAllCartItems();
    }

    @GetMapping("/{id}")
    public CartItems getCartItemById(@PathVariable Long id) {
        return cartItemsService.getCartItemById(id);
    }

    @GetMapping("/cart/{cartId}")
    public List<CartItems> getCartItemsByCartId(
            @PathVariable Long cartId) {
        return cartItemsService.getCartItemsByCartId(cartId);
    }

    @GetMapping("/cart/{cartId}/book/{bookId}")
    public CartItems getCartItemByCartAndBook(
            @PathVariable Long cartId,
            @PathVariable Long bookId) {
        return cartItemsService.getCartItemByCartAndBook(cartId, bookId);
    }

    @PutMapping("/{id}")
    public CartItems updateCartItem(
            @PathVariable Long id,
            @RequestBody CartItems cartItem) {
        return cartItemsService.updateCartItem(id, cartItem);
    }

    @DeleteMapping("/{id}")
    public void deleteCartItem(@PathVariable Long id) {
        cartItemsService.deleteCartItem(id);
    }
}