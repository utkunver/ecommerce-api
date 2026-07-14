package com.utku.ecommerceapi.cart;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {


    @EntityGraph(attributePaths = "customer")
    Optional<Cart> findByCustomerId(Long customerId);

}
