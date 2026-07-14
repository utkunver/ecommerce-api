package com.utku.ecommerceapi.customer.exceptions;

public class DuplicateCustomerEmailException extends RuntimeException {

    public DuplicateCustomerEmailException(String email) {
        super("Customer already exists with email: " + email);
    }
    
}
