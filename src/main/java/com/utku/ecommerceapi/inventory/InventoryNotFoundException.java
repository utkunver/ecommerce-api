package com.utku.ecommerceapi.inventory;

public class InventoryNotFoundException extends RuntimeException {


    public InventoryNotFoundException(Long id) {
        super("Inventory not found with id: " + id);
    }

}
