package com.utku.ecommerceapi.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CheckoutRequest(

        @NotNull(message = "Address id is required")
        @Positive(message = "Address id must be positive")
        Long addressId

) {
}