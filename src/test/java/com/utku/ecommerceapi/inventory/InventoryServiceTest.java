package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.inventory.dto.AddStockRequest;
import com.utku.ecommerceapi.inventory.dto.InventoryResponse;
import com.utku.ecommerceapi.inventory.exceptions.InsufficientStockException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidReservationException;
import com.utku.ecommerceapi.inventory.exceptions.InventoryNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"unchecked", "rawtypes"})
public class InventoryServiceTest {


    private static final long PRODUCT_ID = 1L;

    @Mock
    private InvertoryRepository inventoryRepository;
    @Mock
    private InventoryMapper inventoryMapper;
    @InjectMocks
    private InventoryService inventoryService;

    private Inventory inventory;

    private InventoryResponse inventoryResponse;


    @BeforeEach
    void setUp() {

        Product product = Product.builder()
                .id(PRODUCT_ID)
                .name("Test Product")
                .sku("TEST-PRODUCT-001")
                .price(new BigDecimal("100.00"))
                .active(true)
                .build();

        inventory = Inventory.builder()
                .product(product)
                .totalQuantity(10)
                .reservedQuantity(0)
                .build();


        inventoryResponse = new InventoryResponse(
                null,
                PRODUCT_ID,
                "Test Product",
                15,
                0,
                15,
                null,
                null
        );

    }

    @Test
    void shouldAddStockUsingLockedInventory() {

        AddStockRequest request = new AddStockRequest(5);

        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(inventory));

        when(inventoryMapper.toResponse(inventory))
                .thenReturn(inventoryResponse);

        InventoryResponse result = inventoryService.addStock(PRODUCT_ID, request);

        assertThat(inventory.getTotalQuantity()).isEqualTo(15);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(15);
        assertThat(result).isEqualTo(inventoryResponse);

        verify(inventoryRepository)
                .findByProductIdForUpdate(PRODUCT_ID);

        verify(inventoryRepository).flush();
        verify(inventoryMapper).toResponse(inventory);
    }

    @Test
    void shouldReserveStockUsingLockedInventory() {
        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(inventory));

        when(inventoryMapper.toResponse(inventory))
                .thenReturn(inventoryResponse);

        inventoryService.reserveStock(PRODUCT_ID, 4);

        assertThat(inventory.getTotalQuantity()).isEqualTo(10);
        assertThat(inventory.getReservedQuantity()).isEqualTo(4);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(6);

        verify(inventoryRepository)
                .findByProductIdForUpdate(PRODUCT_ID);

        verify(inventoryRepository).flush();
        verify(inventoryMapper).toResponse(inventory);
    }

    @Test
    void shouldReleaseReservationUsingLockedInventory() {
        inventory.reserve(5);

        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(inventory));

        when(inventoryMapper.toResponse(inventory))
                .thenReturn(inventoryResponse);

        inventoryService.releaseReservation(PRODUCT_ID, 3);

        assertThat(inventory.getReservedQuantity()).isEqualTo(2);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(8);

        verify(inventoryRepository).flush();
        verify(inventoryMapper).toResponse(inventory);
    }

    @Test
    void shouldConfirmReservationUsingLockedInventory() {
        inventory.reserve(5);

        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(inventory));

        when(inventoryMapper.toResponse(inventory))
                .thenReturn(inventoryResponse);

        inventoryService.confirmReservation(PRODUCT_ID, 5);

        assertThat(inventory.getTotalQuantity()).isEqualTo(5);
        assertThat(inventory.getReservedQuantity()).isZero();
        assertThat(inventory.getAvailableQuantity()).isEqualTo(5);

        verify(inventoryRepository).flush();
        verify(inventoryMapper).toResponse(inventory);
    }

    @Test
    void shouldGetInventoryByProductId() {
        when(inventoryRepository.findByProductId(PRODUCT_ID))
                .thenReturn(Optional.of(inventory));

        when(inventoryMapper.toResponse(inventory))
                .thenReturn(inventoryResponse);

        InventoryResponse result =
                inventoryService.getByProductId(PRODUCT_ID);

        assertThat(result).isEqualTo(inventoryResponse);

        verify(inventoryRepository).findByProductId(PRODUCT_ID);
        verify(inventoryMapper).toResponse(inventory);

        verify(inventoryRepository, never()).flush();
        verify(inventoryRepository, never())
                .findByProductIdForUpdate(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenInventoryDoesNotExist() {
        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                inventoryService.reserveStock(PRODUCT_ID, 2)
        )
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessage(
                        "Inventory not found with id: " + PRODUCT_ID
                );

        verify(inventoryRepository, never()).flush();
        verifyNoInteractions(inventoryMapper);
    }

    @Test
    void shouldNotFlushWhenStockIsInsufficient() {
        Inventory limitedInventory = Inventory.builder()
                .product(inventory.getProduct())
                .totalQuantity(5)
                .reservedQuantity(2)
                .build();

        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(limitedInventory));

        assertThatThrownBy(() ->
                inventoryService.reserveStock(PRODUCT_ID, 4)
        )
                .isInstanceOf(InsufficientStockException.class);

        assertThat(limitedInventory.getTotalQuantity()).isEqualTo(5);
        assertThat(limitedInventory.getReservedQuantity()).isEqualTo(2);

        verify(inventoryRepository, never()).flush();
        verifyNoInteractions(inventoryMapper);
    }

    @Test
    void shouldNotFlushWhenReleasedQuantityExceedsReservation() {
        inventory.reserve(3);

        when(inventoryRepository.findByProductIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(inventory));

        assertThatThrownBy(() ->
                inventoryService.releaseReservation(PRODUCT_ID, 4)
        )
                .isInstanceOf(InvalidReservationException.class);

        assertThat(inventory.getReservedQuantity()).isEqualTo(3);

        verify(inventoryRepository, never()).flush();
        verifyNoInteractions(inventoryMapper);
    }

    @Test
    void shouldConfirmReservationsUsingLockedInventoriesInProductIdOrder() {
        Inventory secondInventory = createInventory(2L, 20, 8);

        when(inventoryRepository.findAllByProductIdInForUpdate(anyCollection()))
                .thenReturn(List.of(inventory, secondInventory));

        inventory.reserve(5);

        inventoryService.confirmReservations(
                List.of(
                        new StockReservationCommand(2L, 3),
                        new StockReservationCommand(PRODUCT_ID, 5)
                )
        );

        assertThat(inventory.getTotalQuantity()).isEqualTo(5);
        assertThat(inventory.getReservedQuantity()).isZero();
        assertThat(secondInventory.getTotalQuantity()).isEqualTo(17);
        assertThat(secondInventory.getReservedQuantity()).isEqualTo(5);

        ArgumentCaptor<Collection<Long>> captor =
                ArgumentCaptor.forClass(Collection.class);

        verify(inventoryRepository)
                .findAllByProductIdInForUpdate(captor.capture());
        assertThat(captor.getValue()).containsExactly(PRODUCT_ID, 2L);
        verify(inventoryRepository).flush();
        verifyNoInteractions(inventoryMapper);
    }

    @Test
    void shouldReleaseReservationsUsingLockedInventoriesInProductIdOrder() {
        Inventory secondInventory = createInventory(2L, 20, 8);
        inventory.reserve(5);

        when(inventoryRepository.findAllByProductIdInForUpdate(anyCollection()))
                .thenReturn(List.of(inventory, secondInventory));

        inventoryService.releaseReservations(
                List.of(
                        new StockReservationCommand(2L, 3),
                        new StockReservationCommand(PRODUCT_ID, 5)
                )
        );

        assertThat(inventory.getTotalQuantity()).isEqualTo(10);
        assertThat(inventory.getReservedQuantity()).isZero();
        assertThat(secondInventory.getTotalQuantity()).isEqualTo(20);
        assertThat(secondInventory.getReservedQuantity()).isEqualTo(5);

        ArgumentCaptor<Collection<Long>> captor =
                ArgumentCaptor.forClass(Collection.class);

        verify(inventoryRepository)
                .findAllByProductIdInForUpdate(captor.capture());
        assertThat(captor.getValue()).containsExactly(PRODUCT_ID, 2L);
        verify(inventoryRepository).flush();
        verifyNoInteractions(inventoryMapper);
    }

    @Test
    void shouldThrowExceptionWhenInventoryMissingInBulkReservationConfirmation() {
        inventory.reserve(1);

        when(inventoryRepository.findAllByProductIdInForUpdate(anyCollection()))
                .thenReturn(List.of(inventory));

        assertThatThrownBy(() ->
                inventoryService.confirmReservations(
                        List.of(
                                new StockReservationCommand(PRODUCT_ID, 1),
                                new StockReservationCommand(2L, 1)
                        )
                )
        )
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessage("Inventory not found with id: 2");

        verify(inventoryRepository, never()).flush();
        verifyNoInteractions(inventoryMapper);
    }

    private Inventory createInventory(
            Long productId,
            int totalQuantity,
            int reservedQuantity
    ) {
        Product product = Product.builder()
                .id(productId)
                .name("Test Product " + productId)
                .sku("TEST-PRODUCT-" + productId)
                .price(new BigDecimal("100.00"))
                .active(true)
                .build();

        return Inventory.builder()
                .product(product)
                .totalQuantity(totalQuantity)
                .reservedQuantity(reservedQuantity)
                .build();
    }

}
