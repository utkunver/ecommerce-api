package com.utku.ecommerceapi.customer.address;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    @EntityGraph(attributePaths = "customer")
    List<Address> findAllByCustomerIdAndActiveTrueOrderByCreatedAtDesc(Long customerId);

    @EntityGraph(attributePaths = "customer")
    Optional<Address> findByIdAndCustomerIdAndActiveTrue(Long addressId, Long customerId);


}
