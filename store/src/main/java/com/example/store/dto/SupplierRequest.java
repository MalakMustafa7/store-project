package com.example.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupplierRequest(

        @NotBlank(message = "Supplier name is required")
        @Size(max = 255, message = "Supplier name must not exceed 255 characters")
        String name,

        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,

        @NotBlank(message = "Supplier city is required")
        @Size(max = 60, message = "Supplier city must not exceed 60 characters")
        String city
) {
}
