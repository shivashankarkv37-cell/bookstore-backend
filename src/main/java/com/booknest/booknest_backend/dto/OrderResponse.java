package com.booknest.booknest_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        Long userId,
        BigDecimal totalAmount,
        String status,
        LocalDateTime orderDate,
        String customerName,
        String email,
        String phone,
        String address,
        String city,
        String state,
        String pincode,
        List<OrderItemResponse> items
) {
}