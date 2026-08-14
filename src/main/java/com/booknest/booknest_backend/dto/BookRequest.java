package com.booknest.booknest_backend.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BookRequest(

        @NotBlank
        String title,

        @NotBlank
        String author,

        @NotBlank
        String category,

        @NotNull
        @PositiveOrZero
        BigDecimal price,

        @PositiveOrZero
        BigDecimal originalPrice,

        String description,

        String imageUrl,

        @PositiveOrZero
        Integer stock,

        Boolean featured,

        Boolean bestseller,

        Boolean newest
) {
}