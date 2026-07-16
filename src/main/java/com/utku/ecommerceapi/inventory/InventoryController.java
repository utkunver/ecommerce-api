package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.inventory.dto.AddStockRequest;
import com.utku.ecommerceapi.inventory.dto.InventoryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PatchMapping("/{productId}/stock")
    public InventoryResponse addStock(
            @PathVariable Long productId,
            @Valid @RequestBody AddStockRequest request
    ) {
        return inventoryService.addStock(productId, request);
    }

    @GetMapping("/{productId}")
    public InventoryResponse getByProductId(
            @PathVariable Long productId
    ) {
        return inventoryService.getByProductId(productId);
    }
}