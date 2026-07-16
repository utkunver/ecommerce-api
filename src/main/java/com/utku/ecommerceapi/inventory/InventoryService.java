package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.inventory.dto.AddStockRequest;
import com.utku.ecommerceapi.inventory.dto.InventoryResponse;
import com.utku.ecommerceapi.inventory.exceptions.InventoryNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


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

        Inventory inventory = findInventoryForUpdate(productId);
        inventory.addStock(request.quantity());

        inventoryRepository.flush();
        return inventoryMapper.toResponse(inventory);
    }

    public InventoryResponse getByProductId(Long productId) {

        Inventory inventory = findInventory(productId);
        return inventoryMapper.toResponse(inventory);
    }


    @Transactional
    public InventoryResponse reserveStock(Long productId, Integer quantity) {

        Inventory inventory = findInventoryForUpdate(productId);

        inventory.reserve(quantity);
        inventoryRepository.flush();

        return inventoryMapper.toResponse(inventory);

    }

    @Transactional
    public InventoryResponse releaseReservation(Long productId, Integer quantity) {

        Inventory inventory = findInventoryForUpdate(productId);

        inventory.releaseReservation(quantity);

        inventoryRepository.flush();

        return inventoryMapper.toResponse(inventory);

    }

    @Transactional
    public InventoryResponse confirmReservation(Long productId, Integer quantity) {

        Inventory inventory = findInventoryForUpdate(productId);

        inventory.confirmReservation(quantity);

        inventoryRepository.flush();

        return inventoryMapper.toResponse(inventory);

    }

    @Transactional
    public void reserveStocks(
            List<StockReservationCommand> reservations
    ) {
        List<StockReservationCommand> orderedReservations = sortByProductId(reservations);

        Map<Long, Inventory> inventoryByProductId = findInventoriesForUpdate(orderedReservations);

        for (StockReservationCommand reservation
                : orderedReservations) {

            Inventory inventory =
                    inventoryByProductId.get(
                            reservation.productId()
                    );

            if (inventory == null) {
                throw new InventoryNotFoundException(
                        reservation.productId()
                );
            }

            inventory.reserve(reservation.quantity());
        }

        inventoryRepository.flush();
    }

    @Transactional
    public void confirmReservations(List<StockReservationCommand> commands) {
        List<StockReservationCommand> orderedCommands = sortByProductId(commands);

        Map<Long, Inventory> inventoryByProductId = findInventoriesForUpdate(orderedCommands);

        for (StockReservationCommand command : orderedCommands) {

            Inventory inventory = inventoryByProductId.get(command.productId());

            if (inventory == null) {
                throw new InventoryNotFoundException(command.productId());
            }

            inventory.confirmReservation(command.quantity());
        }

        inventoryRepository.flush();
    }

    @Transactional
    public void releaseReservations(List<StockReservationCommand> commands) {
        List<StockReservationCommand> orderedCommands = sortByProductId(commands);

        Map<Long, Inventory> inventoryByProductId = findInventoriesForUpdate(orderedCommands);

        for (StockReservationCommand command : orderedCommands) {

            Inventory inventory = inventoryByProductId.get(command.productId());

            if (inventory == null) {
                throw new InventoryNotFoundException(command.productId());
            }

            inventory.releaseReservation(command.quantity());
        }

        inventoryRepository.flush();
    }

    private Inventory findInventoryForUpdate(Long productId) {
        return inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() ->
                        new InventoryNotFoundException(productId)
                );
    }

    private Inventory findInventory(Long productId) {
        return inventoryRepository
                .findByProductId(productId)
                .orElseThrow(() ->
                        new InventoryNotFoundException(productId)
                );
    }

    private Map<Long, Inventory> findInventoriesForUpdate(List<StockReservationCommand> commands) {
        List<Long> productIds = commands.stream()
                .map(StockReservationCommand::productId)
                .sorted()
                .toList();

        return inventoryRepository.findAllByProductIdInForUpdate(productIds)
                .stream()
                .collect(Collectors.toMap(inventory -> inventory.getProduct()
                                                  .getId(),
                                          Function.identity()
                ));
    }

    private List<StockReservationCommand> sortByProductId(List<StockReservationCommand> commands) {
        return commands.stream()
                .sorted(Comparator.comparing(StockReservationCommand::productId))
                .toList();
    }

}
