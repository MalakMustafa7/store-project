package com.example.store.dto;

public record ProductResponse(
        Long id,

        String name,

        Integer price,

        Integer stock,

        Long categoryId,

        Long supplierId
) {
}
