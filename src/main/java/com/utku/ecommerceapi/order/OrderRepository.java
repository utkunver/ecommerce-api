package com.utku.ecommerceapi.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "customer")
    Optional<Order> findByIdAndCustomerId(
            Long orderId,
            Long customerId
    );

    @EntityGraph(attributePaths = "customer")
    Page<Order> findAllByCustomerId(
            Long customerId,
            Pageable pageable
    );
}