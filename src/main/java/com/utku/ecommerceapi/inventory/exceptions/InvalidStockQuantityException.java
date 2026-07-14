package com.utku.ecommerceapi.inventory.exceptions;

public class InvalidStockQuantityException extends RuntimeException {

    public InvalidStockQuantityException(String message) {
        super(message);
    }
}