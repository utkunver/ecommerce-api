package com.utku.ecommerceapi.inventory.exceptions;

public class InvalidReservationException extends RuntimeException {

    public InvalidReservationException(String message) {
        super(message);
    }
}