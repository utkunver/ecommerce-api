package com.utku.ecommerceapi.customer.address;

import com.utku.ecommerceapi.customer.Customer;
import com.utku.ecommerceapi.customer.CustomerRepository;
import com.utku.ecommerceapi.customer.address.dto.AddressResponse;
import com.utku.ecommerceapi.customer.address.dto.CreateAddressRequest;
import com.utku.ecommerceapi.customer.address.dto.UpdateAddressRequest;
import com.utku.ecommerceapi.customer.address.exceptions.AddressNotFoundException;
import com.utku.ecommerceapi.customer.exceptions.CustomerNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AddressService {

    private final AddressRepository addressRepository;
    private final CustomerRepository customerRepository;
    private final AddressMapper addressMapper;

    @Transactional
    public AddressResponse create(
            Long customerId,
            CreateAddressRequest request
    ) {
        Customer customer = findActiveCustomer(customerId);

        Address address = Address.builder()
                .customer(customer)
                .title(request.title())
                .recipientName(request.recipientName())
                .phone(request.phone())
                .addressLine(request.addressLine())
                .city(request.city())
                .district(request.district())
                .postalCode(request.postalCode())
                .country(request.country())
                .active(true)
                .build();

        Address savedAddress = addressRepository.save(address);

        return addressMapper.toResponse(savedAddress);
    }

    public List<AddressResponse> getAll(Long customerId) {
        findActiveCustomer(customerId);

        return addressRepository
                .findAllByCustomerIdAndActiveTrueOrderByCreatedAtDesc(
                        customerId
                )
                .stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    public AddressResponse getById(
            Long customerId,
            Long addressId
    ) {
        Address address = findActiveAddress(customerId, addressId);

        return addressMapper.toResponse(address);
    }

    @Transactional
    public AddressResponse update(
            Long customerId,
            Long addressId,
            UpdateAddressRequest request
    ) {
        findActiveCustomer(customerId);

        Address address = findActiveAddress(customerId, addressId);

        address.updateDetails(
                request.title(),
                request.recipientName(),
                request.phone(),
                request.addressLine(),
                request.city(),
                request.district(),
                request.postalCode(),
                request.country()
        );

        addressRepository.flush();

        return addressMapper.toResponse(address);
    }

    @Transactional
    public void delete(
            Long customerId,
            Long addressId
    ) {
        findActiveCustomer(customerId);

        Address address = findActiveAddress(customerId, addressId);

        address.deactivate();
    }

    private Customer findActiveCustomer(Long customerId) {
        return customerRepository
                .findByIdAndActiveTrue(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(customerId)
                );
    }

    private Address findActiveAddress(
            Long customerId,
            Long addressId
    ) {
        return addressRepository
                .findByIdAndCustomerIdAndActiveTrue(
                        addressId,
                        customerId
                )
                .orElseThrow(() ->
                        new AddressNotFoundException(
                                addressId,
                                customerId
                        )
                );
    }
}