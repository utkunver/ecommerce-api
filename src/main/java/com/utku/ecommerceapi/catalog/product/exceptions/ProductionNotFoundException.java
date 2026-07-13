package com.utku.ecommerceapi.catalog.product.exceptions;

public class ProductionNotFoundException extends RuntimeException {

    public ProductionNotFoundException(Long id) {
        super("Production not found with id: " + id);
    }

}

