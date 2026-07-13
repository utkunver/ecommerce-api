package com.utku.ecommerceapi.catalog.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(

        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        boolean active,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        int totalQuantity,
        int reservedQuantity,
        int availableQuantity,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
