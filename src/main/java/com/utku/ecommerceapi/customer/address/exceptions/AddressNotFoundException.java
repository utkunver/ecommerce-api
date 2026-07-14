package com.utku.ecommerceapi.customer.address.exceptions;

public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException(
            Long addressId,
            Long customerId
    ) {
        super(
                "Address not found with id: " + addressId
                        + " for customer id: " + customerId
        );
    }
}