package com.booknest.booknest_backend.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long bookId,
        String title,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal
) {
}