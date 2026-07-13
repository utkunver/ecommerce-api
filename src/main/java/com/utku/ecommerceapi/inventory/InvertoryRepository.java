package com.utku.ecommerceapi.inventory;

import com.utku.ecommerceapi.common.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InvertoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    List<Inventory> findAllByProductIdIn(Collection<Long> productIds);


}
