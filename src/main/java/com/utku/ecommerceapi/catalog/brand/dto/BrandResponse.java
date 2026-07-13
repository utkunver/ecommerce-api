package com.utku.ecommerceapi.catalog.brand.dto;

import java.time.LocalDateTime;

public record BrandResponse(

        Long id,
        String name,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
