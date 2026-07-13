package com.utku.ecommerceapi.catalog.product.exceptions;

public class DuplicateProductSkuException extends RuntimeException {
    public DuplicateProductSkuException(String sku) {
        super("Product already exists with sku: " + sku);
    }
}
