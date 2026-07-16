package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Getter
@SuperBuilder
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(
        name = "order_items", uniqueConstraints = {@UniqueConstraint(
        name = "uq_order_items_order_product", columnNames = {"order_id", "product_id"}
)}
)
public class OrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /*
     * Ürün bilgilerinin sipariş anındaki snapshot'ı.
     */

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "product_sku", nullable = false, length = 64)
    private String productSku;

    @Column(
            name = "unit_price",
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(
            name = "line_total",
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal lineTotal;

    public static OrderItem create(
            Order order,
            Product product,
            int quantity
    ) {
        BigDecimal unitPrice = product.getPrice();

        return OrderItem.builder()
                .order(order)
                .product(product)
                .productName(product.getName())
                .productSku(product.getSku())
                .unitPrice(unitPrice)
                .quantity(quantity)
                .lineTotal(
                        unitPrice.multiply(
                                BigDecimal.valueOf(quantity)
                        )
                )
                .build();
    }

}
