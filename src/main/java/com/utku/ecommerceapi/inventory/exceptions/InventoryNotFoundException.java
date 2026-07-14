package com.utku.ecommerceapi.inventory.exceptions;

public class InventoryNotFoundException extends RuntimeException {


    public InventoryNotFoundException(Long id) {
        super("Inventory not found with id: " + id);
    }

}
