package com.booknest.booknest_backend.service;

import com.booknest.booknest_backend.entity.CartItems;
import com.booknest.booknest_backend.repository.CartItemsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartItemsService {

    private final CartItemsRepository cartItemsRepository;

    public CartItemsService(CartItemsRepository cartItemsRepository) {
        this.cartItemsRepository = cartItemsRepository;
    }

    public CartItems saveCartItem(CartItems cartItem) {
        return cartItemsRepository.save(cartItem);
    }

    public List<CartItems> getAllCartItems() {
        return cartItemsRepository.findAll();
    }

    public CartItems getCartItemById(Long id) {
        return cartItemsRepository.findById(id).orElse(null);
    }

    public List<CartItems> getCartItemsByCartId(Long cartId) {
        return cartItemsRepository.findByCartId(cartId);
    }

    public CartItems getCartItemByCartAndBook(Long cartId, Long bookId) {
        return cartItemsRepository
                .findByCartIdAndBookId(cartId, bookId)
                .orElse(null);
    }

    public CartItems updateCartItem(Long id, CartItems cartItem) {

        CartItems existingCartItem =
                cartItemsRepository.findById(id).orElse(null);

        if (existingCartItem == null) {
            return null;
        }

        existingCartItem.setCartId(cartItem.getCartId());
        existingCartItem.setBookId(cartItem.getBookId());
        existingCartItem.setQuantity(cartItem.getQuantity());

        return cartItemsRepository.save(existingCartItem);
    }

    public void deleteCartItem(Long id) {
        cartItemsRepository.deleteById(id);
    }
}