package com.utku.ecommerceapi.customer.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record UpdateAddressRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must not exceed 100 characters")
        String title,

        @NotBlank(message = "Recipient name is required")
        @Size(max = 200, message = "Recipient name must not exceed 200 characters")
        String recipientName,

        @NotBlank(message = "Phone is required")
        @Pattern(
                regexp = "^[0-9+()\\s-]{7,30}$",
                message = "Phone number format is invalid"
        )
        String phone,

        @NotBlank(message = "Address line is required")
        @Size(max = 500, message = "Address line must not exceed 500 characters")
        String addressLine,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @NotBlank(message = "District is required")
        @Size(max = 100, message = "District must not exceed 100 characters")
        String district,

        @Size(max = 20, message = "Postal code must not exceed 20 characters")
        String postalCode,

        @NotBlank(message = "Country is required")
        @Size(max = 100, message = "Country must not exceed 100 characters")
        String country


) {

    public UpdateAddressRequest {
        title = trim(title);
        recipientName = trim(recipientName);
        phone = trim(phone);
        addressLine = trim(addressLine);
        city = trim(city);
        district = trim(district);
        postalCode = trimToNull(postalCode);
        country = trim(country);
        
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

}
