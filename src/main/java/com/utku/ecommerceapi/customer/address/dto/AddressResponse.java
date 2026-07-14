package com.utku.ecommerceapi.customer.address.dto;

import java.time.LocalDateTime;

public record AddressResponse(
        Long id,
        Long customerId,
        String customerName,
        String title,
        String recipientName,
        String phone,
        String addressLine,
        String city,
        String district,
        String postalCode,
        String country,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
