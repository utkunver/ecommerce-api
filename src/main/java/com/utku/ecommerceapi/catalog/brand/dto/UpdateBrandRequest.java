package com.utku.ecommerceapi.catalog.brand.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateBrandRequest(
        @NotNull(message = "Brand name is required")
        @Size(max = 100, message = "Brand name must not exceed 100 characters")
        String name
) {
}
