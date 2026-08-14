package com.booknest.booknest_backend.repository;

import com.booknest.booknest_backend.entity.CartItems;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemsRepository
        extends JpaRepository<CartItems, Long> {

    List<CartItems> findByCartId(Long cartId);

    Optional<CartItems> findByCartIdAndBookId(
            Long cartId,
            Long bookId
    );

    void deleteByCartId(Long cartId);
}