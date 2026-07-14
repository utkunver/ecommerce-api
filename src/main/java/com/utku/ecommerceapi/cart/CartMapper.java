package com.utku.ecommerceapi.cart;

import com.utku.ecommerceapi.cart.dto.CartItemResponse;
import com.utku.ecommerceapi.cart.dto.CartResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {

    public CartResponse toResponse(
            Cart cart,
            List<CartItem> cartItems
    ) {
        List<CartItemResponse> itemResponses = cartItems
                .stream()
                .map(this::toItemResponse)
                .toList();

        int totalItemCount = cartItems
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        BigDecimal totalAmount = itemResponses
                .stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                cart.getCustomer().getId(),
                itemResponses,
                totalItemCount,
                totalAmount
        );
    }

    public CartResponse emptyResponse(Long customerId) {
        return new CartResponse(
                null,
                customerId,
                List.of(),
                0,
                BigDecimal.ZERO
        );
    }

    private CartItemResponse toItemResponse(CartItem cartItem) {
        BigDecimal unitPrice = cartItem.getProduct().getPrice();

        BigDecimal lineTotal = unitPrice.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
        );

        return new CartItemResponse(
                cartItem.getId(),
                cartItem.getProduct().getId(),
                cartItem.getProduct().getName(),
                cartItem.getProduct().getSku(),
                unitPrice,
                cartItem.getQuantity(),
                lineTotal
        );
    }
}