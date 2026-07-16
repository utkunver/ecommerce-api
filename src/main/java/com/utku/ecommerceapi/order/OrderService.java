package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.cart.Cart;
import com.utku.ecommerceapi.cart.CartItem;
import com.utku.ecommerceapi.cart.CartItemRepository;
import com.utku.ecommerceapi.cart.CartRepository;
import com.utku.ecommerceapi.common.dto.PageResponse;
import com.utku.ecommerceapi.common.exception.InvalidRequestParameterException;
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
import com.utku.ecommerceapi.order.exceptions.OrderNotFoundException;
import com.utku.ecommerceapi.order.exceptions.ProductUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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

    @Transactional
    public OrderResponse confirmPayment(
            Long customerId,
            Long orderId
    ) {
        findActiveCustomer(customerId);

        Order order = findCustomerOrder(
                customerId,
                orderId
        );

        List<OrderItem> orderItems = findOrderItems(orderId);

        order.markAsPaid();

        List<StockReservationCommand> commands =
                createStockCommands(orderItems);

        inventoryService.confirmReservations(commands);

        orderRepository.flush();

        return orderMapper.toResponse(
                order,
                orderItems
        );
    }

    @Transactional
    public OrderResponse cancel(
            Long customerId,
            Long orderId
    ) {
        findActiveCustomer(customerId);

        Order order = findCustomerOrder(
                customerId,
                orderId
        );

        List<OrderItem> orderItems = findOrderItems(orderId);

        order.cancel();

        List<StockReservationCommand> commands =
                createStockCommands(orderItems);

        inventoryService.releaseReservations(commands);

        orderRepository.flush();

        return orderMapper.toResponse(
                order,
                orderItems
        );
    }

    public OrderResponse getById(
            Long customerId,
            Long orderId
    ) {
        findActiveCustomer(customerId);

        Order order = findCustomerOrder(
                customerId,
                orderId
        );

        List<OrderItem> orderItems = findOrderItems(orderId);

        return orderMapper.toResponse(
                order,
                orderItems
        );
    }

    public PageResponse<OrderResponse> getAll(
            Long customerId,
            int page,
            int size
    ) {
        validatePagination(page, size);
        findActiveCustomer(customerId);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Order> orderPage =
                orderRepository.findAllByCustomerId(
                        customerId,
                        pageable
                );

        List<Order> orders = orderPage.getContent();

        if (orders.isEmpty()) {
            return new PageResponse<>(
                    List.of(),
                    orderPage.getNumber(),
                    orderPage.getSize(),
                    orderPage.getTotalElements(),
                    orderPage.getTotalPages(),
                    orderPage.isFirst(),
                    orderPage.isLast()
            );
        }

        List<Long> orderIds = orders.stream()
                .map(Order::getId)
                .toList();

        List<OrderItem> orderItems =
                orderItemRepository.findAllByOrderIds(orderIds);

        Map<Long, List<OrderItem>> itemsByOrderId =
                orderItems.stream()
                        .collect(Collectors.groupingBy(
                                item -> item.getOrder()
                                        .getId(),
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        List<OrderResponse> content = orders.stream()
                .map(order -> {
                    List<OrderItem> items =
                            itemsByOrderId.getOrDefault(
                                    order.getId(),
                                    List.of()
                            );

                    return orderMapper.toResponse(order, items);
                })
                .toList();

        return new PageResponse<>(
                content,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.isFirst(),
                orderPage.isLast()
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

    private Order findCustomerOrder(
            Long customerId,
            Long orderId
    ) {
        return orderRepository
                .findByIdAndCustomerId(
                        orderId,
                        customerId
                )
                .orElseThrow(() ->
                                     new OrderNotFoundException(
                                             orderId,
                                             customerId
                                     )
                );
    }

    private List<OrderItem> findOrderItems(Long orderId) {
        return orderItemRepository
                .findAllByOrderIdOrderByIdAsc(orderId);
    }

    private List<StockReservationCommand> createStockCommands(
            List<OrderItem> orderItems
    ) {
        return orderItems.stream()
                .map(orderItem ->
                             new StockReservationCommand(
                                     orderItem.getProduct()
                                             .getId(),
                                     orderItem.getQuantity()
                             )
                )
                .sorted(Comparator.comparing(
                        StockReservationCommand::productId
                ))
                .toList();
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

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestParameterException("Page number cannot be negative");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestParameterException("Page size must be between 1 and 100");
        }
    }
}
