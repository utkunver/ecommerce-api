package com.utku.ecommerceapi.cart.exceptions;

public class InvalidCartQuantityException extends RuntimeException {
    public InvalidCartQuantityException(String message) {
        super(message);
    }
}
