package com.utku.ecommerceapi.catalog.brand.exceptions;

public class DuplicateBrandNameException extends RuntimeException {

    public DuplicateBrandNameException(String name) {
        super("Brand already exists with name: " + name);
    }

}
