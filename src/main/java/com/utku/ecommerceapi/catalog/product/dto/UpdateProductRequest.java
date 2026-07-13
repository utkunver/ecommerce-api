package com.utku.ecommerceapi.catalog.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @NotNull(message = "Product name is required")
        @Size(max = 100, message = "Product name must not exceed 100 characters")
        String mame,

        @Size(max = 2000, message = "Product description must not exceed 2000 characters")
        String description,

        @NotNull(message = "Product price is required")
        @DecimalMin(value = "0.01", message = "Product price must be greater than or equal to 0.01")
        BigDecimal price,

        @NotNull(message = "Product category is required")
        @Positive(message = "Product category must be greater than 0")
        Long category_id,

        @NotNull(message = "Product brand is required")
        @Positive(message = "Product brand must be greater than 0")
        Long brand_id
) {
}
