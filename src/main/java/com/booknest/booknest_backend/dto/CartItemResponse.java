package com.booknest.booknest_backend.dto;

import java.math.BigDecimal;

public record CartItemResponse(

        Long bookId,
        String title,
        String author,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal,
        String imageUrl

) {
}