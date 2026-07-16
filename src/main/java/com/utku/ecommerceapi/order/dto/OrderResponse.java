package com.utku.ecommerceapi.order.dto;

import com.utku.ecommerceapi.order.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        Long customerId,
        String customerName,
        OrderStatus status,
        BigDecimal totalAmount,

        String recipientName,
        String recipientPhone,
        String shippingAddressLine,
        String shippingCity,
        String shippingDistrict,
        String shippingPostalCode,
        String shippingCountry,

        List<OrderItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}