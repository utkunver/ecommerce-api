package com.utku.ecommerceapi.customer.address;

import com.utku.ecommerceapi.customer.address.dto.AddressResponse;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getCustomer().getId(),
                address.getCustomer().getFullName(),
                address.getTitle(),
                address.getRecipientName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getCity(),
                address.getDistrict(),
                address.getPostalCode(),
                address.getCountry(),
                address.isActive(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}