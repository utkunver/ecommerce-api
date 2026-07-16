package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.cart.Cart;
import com.utku.ecommerceapi.cart.CartItem;
import com.utku.ecommerceapi.cart.CartItemRepository;
import com.utku.ecommerceapi.cart.CartRepository;
import com.utku.ecommerceapi.customer.Customer;
import com.utku.ecommerceapi.customer.CustomerRepository;
import com.utku.ecommerceapi.customer.address.Address;
import com.utku.ecommerceapi.customer.address.AddressRepository;
import com.utku.ecommerceapi.customer.address.exceptions.AddressNotFoundException;
import com.utku.ecommerceapi.customer.exceptions.CustomerNotFoundException;
import com.utku.ecommerceapi.inventory.InventoryService;
import com.utku.ecommerceapi.inventory.StockReservationCommand;
import com.utku.ecommerceapi.order.dto.CheckoutRequest;
import com.utku.ecommerceapi.order.dto.OrderResponse;
import com.utku.ecommerceapi.order.exceptions.EmptyCartException;
import com.utku.ecommerceapi.order.exceptions.ProductUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    private final InventoryService inventoryService;

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse checkout(
            Long customerId,
            CheckoutRequest request
    ) {
        Customer customer = findActiveCustomer(customerId);

        Address address = findActiveAddress(
                customerId,
                request.addressId()
        );

        Cart cart = cartRepository
                .findByCustomerId(customerId)
                .orElseThrow(() ->
                                     new EmptyCartException(customerId)
                );

        List<CartItem> cartItems = cartItemRepository
                .findAllByCartIdOrderByCreatedAtAsc(
                        cart.getId()
                );

        validateCartIsNotEmpty(cartItems,
                               customerId
        );
        validateProductsAreActive(cartItems);

        List<CartItem> orderedCartItems = cartItems
                .stream()
                .sorted(Comparator.comparing(
                        item -> item.getProduct()
                                .getId()
                ))
                .toList();

        List<StockReservationCommand> reservations =
                orderedCartItems.stream()
                        .map(item ->
                                     new StockReservationCommand(
                                             item.getProduct()
                                                     .getId(),
                                             item.getQuantity()
                                     )
                        )
                        .toList();

        inventoryService.reserveStocks(reservations);

        BigDecimal totalAmount =
                calculateTotalAmount(orderedCartItems);

        Order order = Order.builder()
                .orderNumber(UUID.randomUUID()
                                     .toString())
                .customer(customer)
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(totalAmount)

                .recipientName(address.getRecipientName())
                .recipientPhone(address.getPhone())
                .shippingAddressLine(
                        address.getAddressLine()
                )
                .shippingCity(address.getCity())
                .shippingDistrict(address.getDistrict())
                .shippingPostalCode(address.getPostalCode())
                .shippingCountry(address.getCountry())
                .build();

        Order savedOrder =
                orderRepository.saveAndFlush(order);

        List<OrderItem> orderItems = orderedCartItems
                .stream()
                .map(cartItem ->
                             OrderItem.create(
                                     savedOrder,
                                     cartItem.getProduct(),
                                     cartItem.getQuantity()
                             )
                )
                .toList();

        List<OrderItem> savedOrderItems =
                orderItemRepository.saveAllAndFlush(
                        orderItems
                );

        cartItemRepository.deleteAllByCartId(
                cart.getId()
        );

        cartItemRepository.flush();

        return orderMapper.toResponse(
                savedOrder,
                savedOrderItems
        );
    }

    private Customer findActiveCustomer(Long customerId) {
        return customerRepository
                .findByIdAndActiveTrue(customerId)
                .orElseThrow(() ->
                                     new CustomerNotFoundException(customerId)
                );
    }

    private Address findActiveAddress(
            Long customerId,
            Long addressId
    ) {
        return addressRepository
                .findByIdAndCustomerIdAndActiveTrue(
                        addressId,
                        customerId
                )
                .orElseThrow(() ->
                                     new AddressNotFoundException(
                                             addressId,
                                             customerId
                                     )
                );
    }

    private void validateCartIsNotEmpty(
            List<CartItem> cartItems,
            Long customerId
    ) {
        if (cartItems.isEmpty()) {
            throw new EmptyCartException(customerId);
        }
    }

    private void validateProductsAreActive(
            List<CartItem> cartItems
    ) {
        cartItems.stream()
                .map(CartItem::getProduct)
                .filter(product -> !product.isActive())
                .findFirst()
                .ifPresent(product -> {
                    throw new ProductUnavailableException(
                            product.getId()
                    );
                });
    }

    private BigDecimal calculateTotalAmount(
            List<CartItem> cartItems
    ) {
        return cartItems.stream()
                .map(cartItem ->
                             cartItem.getProduct()
                                     .getPrice()
                                     .multiply(
                                             BigDecimal.valueOf(
                                                     cartItem.getQuantity()
                                             )
                                     )
                )
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}