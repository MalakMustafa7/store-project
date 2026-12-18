package com.example.store.dto;

import jakarta.validation.constraints.*;

public record ProductRequest(

        @NotBlank(message = "Product name is required")
        @Size(max = 255, message = "Product name must not exceed 255 characters")
        String name,

        @NotNull(message = "Product price is required")
        @Positive(message = "Product price must be greater than zero")
        Integer price,

        @NotNull(message = "Product stock is required")
        @PositiveOrZero(message = "Product stock cannot be negative")
        Integer stock,

        @NotNull(message = "Category ID is required")
        @Positive(message = "Category ID must be greater than zero")
        Long categoryId,

        @NotNull(message = "Supplier ID is required")
        @Positive(message = "Supplier ID must be greater than zero")
        Long supplierId
) {
}
