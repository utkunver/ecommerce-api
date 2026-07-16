package com.utku.ecommerceapi.order.exceptions;

public class EmptyCartException extends RuntimeException {

    public EmptyCartException(Long customerId) {
        super(
                "Cannot create order because cart is empty "
                        + "for customer id: " + customerId
        );
    }
}