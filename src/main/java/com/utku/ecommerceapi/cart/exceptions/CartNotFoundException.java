package com.utku.ecommerceapi.cart.exceptions;

public class CartNotFoundException extends RuntimeException {

    public CartNotFoundException(Long customerId) {
        super("Cart not found for customer id: " + customerId);
    }
}