package com.booknest.booknest_backend.service;

import com.booknest.booknest_backend.dto.AddToCartRequest;
import com.booknest.booknest_backend.dto.CartItemResponse;
import com.booknest.booknest_backend.dto.CartResponse;
import com.booknest.booknest_backend.dto.UpdateCartRequest;

import com.booknest.booknest_backend.entity.Books;
import com.booknest.booknest_backend.entity.Cart;
import com.booknest.booknest_backend.entity.CartItems;

import com.booknest.booknest_backend.exception.InsufficientStockException;
import com.booknest.booknest_backend.exception.ResourceNotFoundException;

import com.booknest.booknest_backend.repository.BooksRepository;
import com.booknest.booknest_backend.repository.CartItemsRepository;
import com.booknest.booknest_backend.repository.CartRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemsRepository cartItemsRepository;
    private final BooksRepository booksRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemsRepository cartItemsRepository,
            BooksRepository booksRepository) {

        this.cartRepository = cartRepository;
        this.cartItemsRepository = cartItemsRepository;
        this.booksRepository = booksRepository;
    }

    // GET CART
    public CartResponse getCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        List<CartItems> cartItems =
                cartItemsRepository.findByCartId(cart.getId());

        List<CartItemResponse> items = new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        for (CartItems cartItem : cartItems) {

            Books book =
                    booksRepository.findById(cartItem.getBookId())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Book not found"
                                    ));

            BigDecimal subtotal =
                    book.getPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            cartItem.getQuantity()
                                    )
                            );

            total = total.add(subtotal);

            items.add(
                    buildCartItemResponse(
                            cartItem,
                            book
                    )
            );
        }

        return new CartResponse(
                cart.getId(),
                userId,
                items,
                total
        );
    }

    // ADD BOOK TO CART
    @Transactional
    public CartItemResponse addToCart(
            Long userId,
            Long bookId,
            AddToCartRequest request) {

        Cart cart = getOrCreateCart(userId);

        Books book =
                booksRepository.findById(bookId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Book not found"
                                ));

        CartItems cartItem =
                cartItemsRepository
                        .findByCartIdAndBookId(
                                cart.getId(),
                                bookId
                        )
                        .orElse(null);

        int finalQuantity;

        if (cartItem == null) {

            cartItem = new CartItems();

            cartItem.setCartId(cart.getId());
            cartItem.setBookId(bookId);

            finalQuantity = request.quantity();

        } else {

            finalQuantity =
                    cartItem.getQuantity()
                            + request.quantity();
        }

        if (finalQuantity > book.getStock()) {

            throw new InsufficientStockException(
                    "Only "
                            + book.getStock()
                            + " copies are available"
            );
        }

        cartItem.setQuantity(finalQuantity);

        cartItemsRepository.save(cartItem);

        return buildCartItemResponse(
                cartItem,
                book
        );
    }

    // UPDATE QUANTITY
    @Transactional
    public CartItemResponse updateQuantity(
            Long userId,
            Long bookId,
            UpdateCartRequest request) {

        Cart cart = getOrCreateCart(userId);

        Books book =
                booksRepository.findById(bookId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Book not found"
                                ));

        CartItems cartItem =
                cartItemsRepository
                        .findByCartIdAndBookId(
                                cart.getId(),
                                bookId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Book is not in cart"
                                ));

        if (request.quantity() > book.getStock()) {

            throw new InsufficientStockException(
                    "Only "
                            + book.getStock()
                            + " copies are available"
            );
        }

        cartItem.setQuantity(
                request.quantity()
        );

        cartItemsRepository.save(cartItem);

        return buildCartItemResponse(
                cartItem,
                book
        );
    }

    // REMOVE BOOK
    @Transactional
    public void removeFromCart(
            Long userId,
            Long bookId) {

        Cart cart = getOrCreateCart(userId);

        CartItems cartItem =
                cartItemsRepository
                        .findByCartIdAndBookId(
                                cart.getId(),
                                bookId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Book is not in cart"
                                ));

        cartItemsRepository.delete(cartItem);
    }

    // CLEAR CART
    @Transactional
    public void clearCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        cartItemsRepository.deleteByCartId(
                cart.getId()
        );
    }

    // GET OR CREATE CART
    private Cart getOrCreateCart(Long userId) {

        return cartRepository
                .findByUserId(userId)
                .orElseGet(() -> {

                    Cart cart = new Cart();

                    cart.setUserId(userId);

                    return cartRepository.save(cart);
                });
    }

    // BUILD RESPONSE
    private CartItemResponse buildCartItemResponse(
            CartItems cartItem,
            Books book) {

        BigDecimal subtotal =
                book.getPrice()
                        .multiply(
                                BigDecimal.valueOf(
                                        cartItem.getQuantity()
                                )
                        );

        return new CartItemResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                cartItem.getQuantity(),
                subtotal,
                book.getImageUrl()
        );
    }
}