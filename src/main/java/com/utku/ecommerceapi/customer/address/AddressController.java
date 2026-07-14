package com.utku.ecommerceapi.customer.address;

import com.utku.ecommerceapi.customer.address.dto.AddressResponse;
import com.utku.ecommerceapi.customer.address.dto.CreateAddressRequest;
import com.utku.ecommerceapi.customer.address.dto.UpdateAddressRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateAddressRequest request
    ) {
        return addressService.create(customerId, request);
    }

    @GetMapping
    public List<AddressResponse> getAll(
            @PathVariable Long customerId
    ) {
        return addressService.getAll(customerId);
    }

    @GetMapping("/{addressId}")
    public AddressResponse getById(
            @PathVariable Long customerId,
            @PathVariable Long addressId
    ) {
        return addressService.getById(customerId, addressId);
    }

    @PutMapping("/{addressId}")
    public AddressResponse update(
            @PathVariable Long customerId,
            @PathVariable Long addressId,
            @Valid @RequestBody UpdateAddressRequest request
    ) {
        return addressService.update(
                customerId,
                addressId,
                request
        );
    }

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long customerId,
            @PathVariable Long addressId
    ) {
        addressService.delete(customerId, addressId);
    }
}