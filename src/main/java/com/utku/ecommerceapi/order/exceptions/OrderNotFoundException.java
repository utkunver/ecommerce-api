package com.utku.ecommerceapi.order.exceptions;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(
            Long orderId,
            Long customerId
    ) {
        super("Order not found with id: " + orderId + " for customer id: " + customerId);
    }
}
