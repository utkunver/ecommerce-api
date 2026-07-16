package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.common.entity.BaseEntity;
import com.utku.ecommerceapi.customer.Customer;
import com.utku.ecommerceapi.order.exceptions.InvalidOrderStatusTransitionException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@Entity
@SuperBuilder
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseEntity {

    @Column(name = "order_number", nullable = false, unique = true, length = 36)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    /*
     * Teslimat adresinin sipariş anındaki snapshot'ı.
     */

    @Column(name = "recipient_name", nullable = false, length = 200)
    private String recipientName;

    @Column(name = "recipient_phone", nullable = false, length = 30)
    private String recipientPhone;

    @Column(name = "shipping_address_line", nullable = false, length = 500)
    private String shippingAddressLine;

    @Column(name = "shipping_city", nullable = false, length = 100)
    private String shippingCity;

    @Column(name = "shipping_district", nullable = false, length = 100)
    private String shippingDistrict;

    @Column(name = "shipping_postal_code", length = 20)
    private String shippingPostalCode;

    @Column(name = "shipping_country", nullable = false, length = 100)
    private String shippingCountry;

    public void markAsPaid() {
        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new InvalidOrderStatusTransitionException(
                    orderNumber,
                    "only pending orders can be marked as paid"
            );
        }
        this.status = OrderStatus.PAID;
    }

    public void cancel() {
        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new InvalidOrderStatusTransitionException(
                    orderNumber,
                    "only pending orders can be cancelled"
            );
        }
        this.status = OrderStatus.CANCELLED;
    }
}
