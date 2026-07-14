package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.inventory.exceptions.InsufficientStockException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidReservationException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidStockQuantityException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class InventoryTest {

    @Test
    void shouldAddStock() {
        Inventory inventory = createInventory(10, 0);
        inventory.addStock(5);


        assertThat(inventory.getTotalQuantity()).isEqualTo(15);
        assertThat(inventory.getReservedQuantity()).isZero();
        assertThat(inventory.getAvailableQuantity()).isEqualTo(15);
    }


    @Test
    void shouldReservedAvailableStock() {
        Inventory inventory = createInventory(20, 0);
        inventory.reserve(5);

        assertThat(inventory.getReservedQuantity()).isEqualTo(5);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(15);
        assertThat(inventory.getTotalQuantity()).isEqualTo(20);

    }

    @Test
    void shouldThrowExceptionWhenAvailableStockInsufficient() {
        Inventory inventory = createInventory(5, 2);

        assertThatThrownBy(() -> inventory.reserve(4))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Requested: 4")
                .hasMessageContaining("available: 3");

        assertThat(inventory.getAvailableQuantity()).isEqualTo(3);
        assertThat(inventory.getReservedQuantity()).isEqualTo(2);
        assertThat(inventory.getTotalQuantity()).isEqualTo(5);
    }

    @Test
    void shouldReleaseReservedStock() {
        Inventory inventory = createInventory(20, 5);

        inventory.releaseReservation(3);

        assertThat(inventory.getReservedQuantity()).isEqualTo(2);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(18);
        assertThat(inventory.getTotalQuantity()).isEqualTo(20);
    }

    @Test
    void shouldThrowExceptionWhenReleasedQuantityExceedsReservedQuantity() {
        Inventory inventory = createInventory(20, 5);

        assertThatThrownBy(() -> inventory.releaseReservation(6))
                .isInstanceOf(InvalidReservationException.class)
                .hasMessageContaining("Released quantity cannot exceed reserved quantity");

        assertThat(inventory.getReservedQuantity()).isEqualTo(5);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(15);
        assertThat(inventory.getTotalQuantity()).isEqualTo(20);
    }

    @Test
    void shouldConfirmReservation() {
        Inventory inventory = createInventory(20, 5);

        inventory.confirmReservation(3);

        assertThat(inventory.getReservedQuantity()).isEqualTo(2);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(15);
        assertThat(inventory.getTotalQuantity()).isEqualTo(17);
    }

    @Test
    void shouldThrowExceptionWhenConfirmedQuantityExceedsReservedQuantity() {
        Inventory inventory = createInventory(20, 5);

        assertThatThrownBy(() -> inventory.confirmReservation(6))
                .isInstanceOf(InvalidReservationException.class)
                .hasMessageContaining("Confirmed quantity cannot exceed reserved quantity");

        assertThat(inventory.getReservedQuantity()).isEqualTo(5);
        assertThat(inventory.getAvailableQuantity()).isEqualTo(15);
        assertThat(inventory.getTotalQuantity()).isEqualTo(20);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -5})
    void shouldRejectNegativeQuantities(int quantity) {

        assertThatThrownBy(() -> createInventory(10, 2).addStock(quantity))
                .isInstanceOf(InvalidStockQuantityException.class)
                .hasMessageContaining("Stock quantity must be greater than zero");

        assertThatThrownBy(
                () -> createInventory(10, 2).reserve(quantity)
        )
                .isInstanceOf(InvalidStockQuantityException.class)
                .hasMessage("Stock quantity must be greater than zero");


        assertThatThrownBy(
                () -> createInventory(10, 2)
                        .releaseReservation(quantity)
        )
                .isInstanceOf(InvalidStockQuantityException.class)
                .hasMessage("Stock quantity must be greater than zero");

        assertThatThrownBy(
                () -> createInventory(10, 2)
                        .confirmReservation(quantity)
        )
                .isInstanceOf(InvalidStockQuantityException.class)
                .hasMessage("Stock quantity must be greater than zero");


    }


    private Inventory createInventory(
            int totalQuantity,
            int reservedQuantity
    ) {
        return Inventory.builder()
                .product(createProduct())
                .totalQuantity(totalQuantity)
                .reservedQuantity(reservedQuantity)
                .build();

    }

    private Product createProduct() {
        return Product.builder()
                .id(1L)
                .name("Test Product")
                .sku("TEST-PRODUCT-001")
                .price(new BigDecimal("100.00"))
                .active(true)
                .build();
    }
}
