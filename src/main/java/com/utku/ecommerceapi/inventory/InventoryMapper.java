package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.inventory.dto.InventoryResponse;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {


    public InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory
                        .getProduct()
                        .getId(),
                inventory
                        .getProduct()
                        .getName(),
                inventory.getTotalQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getVersion(),
                inventory.getUpdatedAt()
        );
    }

}
