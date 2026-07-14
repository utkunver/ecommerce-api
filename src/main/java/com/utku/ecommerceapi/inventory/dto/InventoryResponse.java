package com.utku.ecommerceapi.inventory.dto;

import java.time.LocalDateTime;

public record InventoryResponse(
        Long id,
        Long productId,
        String productName,
        int totalQuantity,
        int reservedQuantity,
        int availableQuantity,
        Long version,
        LocalDateTime updatedAt
) {
}
