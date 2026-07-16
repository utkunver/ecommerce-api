package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.order.exceptions.InvalidOrderStatusTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderTest {

    @Test
    void shouldMarkPendingOrderAsPaid() {
        Order order = createOrder(OrderStatus.PENDING_PAYMENT);

        order.markAsPaid();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldCancelPendingOrder() {
        Order order = createOrder(OrderStatus.PENDING_PAYMENT);

        order.cancel();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRejectMarkingCancelledOrderAsPaid() {
        Order order = createOrder(OrderStatus.CANCELLED);

        assertThatThrownBy(order::markAsPaid)
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessage(
                        "Invalid status transition for order ORDER-001: only pending orders can be marked as paid"
                );

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRejectMarkingPaidOrderAsPaid() {
        Order order = createOrder(OrderStatus.PAID);

        assertThatThrownBy(order::markAsPaid)
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessage(
                        "Invalid status transition for order ORDER-001: only pending orders can be marked as paid"
                );

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldRejectCancellingPaidOrder() {
        Order order = createOrder(OrderStatus.PAID);

        assertThatThrownBy(order::cancel)
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessage(
                        "Invalid status transition for order ORDER-001: only pending orders can be cancelled"
                );

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldRejectCancellingCancelledOrder() {
        Order order = createOrder(OrderStatus.CANCELLED);

        assertThatThrownBy(order::cancel)
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessage(
                        "Invalid status transition for order ORDER-001: only pending orders can be cancelled"
                );

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    private Order createOrder(OrderStatus status) {
        return Order.builder()
                .orderNumber("ORDER-001")
                .status(status)
                .totalAmount(new BigDecimal("100.00"))
                .recipientName("Test Customer")
                .recipientPhone("5551112233")
                .shippingAddressLine("Test Address")
                .shippingCity("Istanbul")
                .shippingDistrict("Kadikoy")
                .shippingPostalCode("34000")
                .shippingCountry("Turkey")
                .build();
    }
}
