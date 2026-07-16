package com.utku.ecommerceapi.inventory;

public record StockReservationCommand(
        Long productId,
        int quantity
) {
}