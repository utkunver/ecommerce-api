package com.utku.ecommerceapi.catalog.product;

import com.utku.ecommerceapi.catalog.product.dto.ProductResponse;
import com.utku.ecommerceapi.common.entity.Inventory;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(
            Product product,
            Inventory inventory
    ) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getBrand().getId(),
                product.getBrand().getName(),
                inventory.getTotalQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );

    }

}
