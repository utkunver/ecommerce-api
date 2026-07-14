package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.common.entity.BaseEntity;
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
        if (quantity <= 0) {
            throw new InvalidStockQuantityException(
                    "Stock quantity must be greater than zero"
            );
        }

        this.totalQuantity += quantity;
    }

}



