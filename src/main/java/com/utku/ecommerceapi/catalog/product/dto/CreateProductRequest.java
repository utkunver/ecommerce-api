package com.utku.ecommerceapi.catalog.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductRequest(

        @NotNull(message = "Product name is required")
        @Size(max = 100, message = "Product name must not exceed 100 characters")
        String name,

        @Size(max = 2000, message = "Product description must not exceed 2000 characters")
        String description,

        @NotNull(message = "Product SKU is required")
        @Size(max = 64, message = "Product SKU must not exceed 64 characters")
        String sku,

        @NotNull(message = "Product price is required")
        @DecimalMin(value = "0.01", message = "Product price must be greater than or equal to 0.01")
        @Digits(integer = 17, fraction = 2, message = "Price must have at most 17 integer and 2 decimal digits")
        BigDecimal price,

        @NotNull(message = "Product category is required")
        @Positive(message = "Product category must be greater than 0")
        Long categoryId,

        @NotNull(message = "Product brand is required")
        @Positive(message = "Product brand must be greater than 0")
        Long brandId

) {
}
