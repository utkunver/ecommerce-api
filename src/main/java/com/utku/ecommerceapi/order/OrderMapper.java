package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.order.dto.OrderItemResponse;
import com.utku.ecommerceapi.order.dto.OrderResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(
            Order order,
            List<OrderItem> orderItems
    ) {
        List<OrderItemResponse> itemResponses =
                orderItems.stream()
                        .map(this::toItemResponse)
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomer().getId(),
                order.getCustomer().getFullName(),
                order.getStatus(),
                order.getTotalAmount(),

                order.getRecipientName(),
                order.getRecipientPhone(),
                order.getShippingAddressLine(),
                order.getShippingCity(),
                order.getShippingDistrict(),
                order.getShippingPostalCode(),
                order.getShippingCountry(),

                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private OrderItemResponse toItemResponse(
            OrderItem orderItem
    ) {
        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getProduct().getId(),
                orderItem.getProductName(),
                orderItem.getProductSku(),
                orderItem.getUnitPrice(),
                orderItem.getQuantity(),
                orderItem.getLineTotal()
        );
    }
}