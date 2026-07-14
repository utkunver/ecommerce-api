package com.utku.ecommerceapi.cart;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = {"product", "product.category", "product.brand"})
    List<CartItem> findAllByCartIdOrderByCreatedAtAsc(Long cartId);

    @EntityGraph(attributePaths = "product")
    Optional<CartItem> findByCartIdAndProductId(
            Long cartId,
            Long productId
    );

    @EntityGraph(attributePaths = "product")
    Optional<CartItem> findByIdAndCartId(
            Long cartItemId,
            Long cartId
    );


    void deleteAllByCartId(Long cartId);
}