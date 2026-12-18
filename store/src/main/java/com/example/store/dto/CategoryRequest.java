package com.example.store.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
        @NotBlank(message = "category name is required")
        String name
) {
}
