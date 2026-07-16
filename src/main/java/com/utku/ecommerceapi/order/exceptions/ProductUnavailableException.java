package com.utku.ecommerceapi.order.exceptions;

public class ProductUnavailableException
        extends RuntimeException {

    public ProductUnavailableException(Long productId) {
        super(
                "Product is no longer available with id: "
                        + productId
        );
    }
}