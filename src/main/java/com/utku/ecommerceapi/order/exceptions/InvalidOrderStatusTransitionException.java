package com.utku.ecommerceapi.order.exceptions;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(
            String orderNumber,
            String message
    ) {
        super("Invalid status transition for order " + orderNumber + ": " + message);
    }
}
