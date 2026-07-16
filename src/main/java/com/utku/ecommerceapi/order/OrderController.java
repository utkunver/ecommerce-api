package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.order.dto.CheckoutRequest;
import com.utku.ecommerceapi.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(
            @PathVariable Long customerId,
            @Valid @RequestBody CheckoutRequest request
    ) {
        return orderService.checkout(
                customerId,
                request
        );
    }
}