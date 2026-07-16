package com.utku.ecommerceapi.inventory;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InvertoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    List<Inventory> findAllByProductIdIn(Collection<Long> productIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select inventory
            from Inventory inventory
            where inventory.product.id = :productId
            """)
    Optional<Inventory> findByProductIdForUpdate(@Param("productId") Long productId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
                    select inventory
                    from Inventory inventory
                    where inventory.product.id in :productIds
                    order by inventory.product.id
                    """
    )
    List<Inventory> findAllByProductIdInForUpdate(
            @Param("productIds") Collection<Long> productIds
    );

}
