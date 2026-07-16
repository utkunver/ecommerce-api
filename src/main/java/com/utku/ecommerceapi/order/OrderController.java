package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.common.dto.PageResponse;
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

    @GetMapping("/{orderId}")
    public OrderResponse getById(
            @PathVariable Long customerId,
            @PathVariable Long orderId
    ) {
        return orderService.getById(
                customerId,
                orderId
        );
    }

    @GetMapping
    public PageResponse<OrderResponse> getAll(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return orderService.getAll(
                customerId,
                page,
                size
        );
    }

    @PostMapping("/{orderId}/payment-confirmation")
    public OrderResponse confirmPayment(
            @PathVariable Long customerId,
            @PathVariable Long orderId
    ) {
        return orderService.confirmPayment(
                customerId,
                orderId
        );
    }

    @PostMapping("/{orderId}/cancellation")
    public OrderResponse cancel(
            @PathVariable Long customerId,
            @PathVariable Long orderId
    ) {
        return orderService.cancel(
                customerId,
                orderId
        );
    }
}
