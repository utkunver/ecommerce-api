package com.utku.ecommerceapi.catalog.category.dto;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long id,
        String name,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
