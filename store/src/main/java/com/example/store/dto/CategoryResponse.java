package com.example.store.dto;

public record CategoryResponse(
        Long categoryId,
        String name,
        int productCount,
        long stockValue
) {
}
