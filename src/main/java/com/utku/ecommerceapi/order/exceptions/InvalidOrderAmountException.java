package com.utku.ecommerceapi.order.exceptions;

public class InvalidOrderAmountException extends RuntimeException {

    public InvalidOrderAmountException(String message) {
        super(message);
    }
}
