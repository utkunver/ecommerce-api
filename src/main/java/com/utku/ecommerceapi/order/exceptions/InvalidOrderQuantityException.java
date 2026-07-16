package com.utku.ecommerceapi.order.exceptions;

public class InvalidOrderQuantityException extends RuntimeException {

    public InvalidOrderQuantityException(String message) {
        super(message);
    }
}
