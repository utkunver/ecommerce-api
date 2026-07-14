package com.utku.ecommerceapi.cart.exceptions;

public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException(
            Long cartItemId,
            Long customerId
    ) {
        super(
                "Cart item not found with id: " + cartItemId
                        + " for customer id: " + customerId
        );
    }
}