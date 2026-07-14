package com.utku.ecommerceapi.cart;

import com.utku.ecommerceapi.cart.dto.AddCartItemRequest;
import com.utku.ecommerceapi.cart.dto.CartResponse;
import com.utku.ecommerceapi.cart.dto.UpdateCartItemQuantityRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse addItem(
            @PathVariable Long customerId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addItem(customerId, request);
    }

    @GetMapping
    public CartResponse getCart(
            @PathVariable Long customerId
    ) {
        return cartService.getCart(customerId);
    }

    @PatchMapping("/items/{cartItemId}")
    public CartResponse updateItemQuantity(
            @PathVariable Long customerId,
            @PathVariable Long cartItemId,
            @Valid @RequestBody
            UpdateCartItemQuantityRequest request
    ) {
        return cartService.updateItemQuantity(
                customerId,
                cartItemId,
                request
        );
    }

    @DeleteMapping("/items/{cartItemId}")
    public CartResponse removeItem(
            @PathVariable Long customerId,
            @PathVariable Long cartItemId
    ) {
        return cartService.removeItem(
                customerId,
                cartItemId
        );
    }

    @DeleteMapping("/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(
            @PathVariable Long customerId
    ) {
        cartService.clearCart(customerId);
    }
}