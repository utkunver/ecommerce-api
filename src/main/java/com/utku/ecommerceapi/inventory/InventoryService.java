package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.inventory.dto.AddStockRequest;
import com.utku.ecommerceapi.inventory.dto.InventoryResponse;
import com.utku.ecommerceapi.inventory.exceptions.InventoryNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

    private final InvertoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;


    @Transactional
    public InventoryResponse addStock(
            Long productId,
            AddStockRequest request
    ) {

        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));

        inventory.addStock(request.quantity());
        inventoryRepository.flush();

        return inventoryMapper.toResponse(inventory);
    }

    public InventoryResponse getByProductId(Long productId) {

        Inventory inventory = inventoryRepository
                .findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));

        return inventoryMapper.toResponse(inventory);
    }

}
