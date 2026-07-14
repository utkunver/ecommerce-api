package com.utku.ecommerceapi.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long id,
        Long customerId,
        List<CartItemResponse> items,
        int totalItemCount,
        BigDecimal totalAmount
) {
}