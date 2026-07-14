package com.utku.ecommerceapi.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCustomerRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 250, message = "Email must not exceed 250 characters")
        String email,

        @Pattern(
                regexp = "^[0-9+()\\s-]{7,30}$",
                message = "Phone number format is invalid"
        )
        String phone


) {
    public UpdateCustomerRequest {
        firstName = trim(firstName);
        lastName = trim(lastName);
        email = trim(email);
        phone = trimToNull(phone);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();

        return trimmedValue.isEmpty()
                ? null
                : trimmedValue;
    }
}
