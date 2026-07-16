package com.utku.ecommerceapi.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findAllByOrderIdOrderByIdAsc(Long orderId);

    @Query("""
            select orderItem
            from OrderItem orderItem
            join fetch orderItem.product
            where orderItem.order.id in :orderIds
            order by orderItem.order.id asc, orderItem.id asc
            """)
    List<OrderItem> findAllByOrderIds(
            @Param("orderIds") Collection<Long> orderIds
    );
}
