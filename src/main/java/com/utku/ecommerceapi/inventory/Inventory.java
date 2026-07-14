package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.common.entity.BaseEntity;
import com.utku.ecommerceapi.inventory.exceptions.InsufficientStockException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidReservationException;
import com.utku.ecommerceapi.inventory.exceptions.InvalidStockQuantityException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@Entity
@SuperBuilder
@Table(name = "inventories")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "product_id",
            nullable = false,
            unique = true
    )
    private Product product;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    @Version
    private Long version;

    public int getAvailableQuantity() {
        return totalQuantity - reservedQuantity;
    }

    public void addStock(int quantity) {
        validatePositiveQuantity(quantity);
        this.totalQuantity += quantity;
    }

    public void reserve(int quantity) {

        validatePositiveQuantity(quantity);
        if (getAvailableQuantity() < quantity) {
            throw new InsufficientStockException(
                    product.getId(),
                    quantity,
                    getAvailableQuantity()
            );
        }
        reservedQuantity += quantity;
    }

    public void releaseReservation(int quantity) {
        validatePositiveQuantity(quantity);

        if (reservedQuantity < quantity) {
            throw new InvalidReservationException(
                    "Released quantity cannot exceed reserved quantity"
            );
        }

        reservedQuantity -= quantity;
    }

    public void confirmReservation(int quantity) {
        validatePositiveQuantity(quantity);

        if (quantity > reservedQuantity) {
            throw new InvalidReservationException(
                    "Confirmed quantity cannot exceed reserved quantity"
            );
        }
        totalQuantity -= quantity;
        reservedQuantity -= quantity;

    }

    public void validatePositiveQuantity(int quantity) {

        if (quantity <= 0) {
            throw new InvalidStockQuantityException(
                    "Stock quantity must be greater than zero"
            );
        }
    }

}



