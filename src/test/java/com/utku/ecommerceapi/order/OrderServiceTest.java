package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.cart.CartItemRepository;
import com.utku.ecommerceapi.cart.CartRepository;
import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.common.dto.PageResponse;
import com.utku.ecommerceapi.common.exception.InvalidRequestParameterException;
import com.utku.ecommerceapi.customer.Customer;
import com.utku.ecommerceapi.customer.CustomerRepository;
import com.utku.ecommerceapi.customer.address.AddressRepository;
import com.utku.ecommerceapi.inventory.InventoryService;
import com.utku.ecommerceapi.order.dto.OrderResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    private static final long CUSTOMER_ID = 1L;

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private InventoryService inventoryService;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Spy
    private OrderMapper orderMapper;
    @InjectMocks
    private OrderService orderService;

    @Test
    void getAll_shouldFetchOrderItemsWithSingleBatchQuery() {
        Customer customer = createCustomer();
        Order firstOrder = createOrder(10L, "ORDER-010", customer);
        Order secondOrder = createOrder(20L, "ORDER-020", customer);
        Product firstProduct = createProduct(100L);
        Product secondProduct = createProduct(200L);

        OrderItem firstItem = createOrderItem(1000L, firstOrder, firstProduct, 2);
        OrderItem secondItem = createOrderItem(2000L, secondOrder, secondProduct, 3);

        when(customerRepository.findByIdAndActiveTrue(CUSTOMER_ID))
                .thenReturn(Optional.of(customer));
        when(orderRepository.findAllByCustomerId(eq(CUSTOMER_ID), any()))
                .thenReturn(createPage(List.of(firstOrder, secondOrder), 0, 20));
        when(orderItemRepository.findAllByOrderIds(anyCollection()))
                .thenReturn(List.of(firstItem, secondItem));

        PageResponse<OrderResponse> response =
                orderService.getAll(CUSTOMER_ID, 0, 20);

        assertThat(response.content()).hasSize(2);
        assertThat(response.content().get(0).id()).isEqualTo(firstOrder.getId());
        assertThat(response.content().get(0).items())
                .extracting("id")
                .containsExactly(firstItem.getId());
        assertThat(response.content().get(1).id()).isEqualTo(secondOrder.getId());
        assertThat(response.content().get(1).items())
                .extracting("id")
                .containsExactly(secondItem.getId());

        verify(orderItemRepository, times(1))
                .findAllByOrderIds(List.of(firstOrder.getId(), secondOrder.getId()));
        verify(orderItemRepository, never())
                .findAllByOrderIdOrderByIdAsc(anyLong());
    }

    @Test
    void getAll_shouldNotQueryOrderItemsWhenPageIsEmpty() {
        Customer customer = createCustomer();

        when(customerRepository.findByIdAndActiveTrue(CUSTOMER_ID))
                .thenReturn(Optional.of(customer));
        when(orderRepository.findAllByCustomerId(eq(CUSTOMER_ID), any()))
                .thenReturn(createPage(List.of(), 0, 20));

        PageResponse<OrderResponse> response =
                orderService.getAll(CUSTOMER_ID, 0, 20);

        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
        assertThat(response.totalPages()).isZero();

        verify(orderItemRepository, never())
                .findAllByOrderIds(anyCollection());
        verify(orderItemRepository, never())
                .findAllByOrderIdOrderByIdAsc(anyLong());
    }

    @Test
    void getAll_shouldPreserveItemGrouping() {
        Customer customer = createCustomer();
        Order firstOrder = createOrder(10L, "ORDER-010", customer);
        Order secondOrder = createOrder(20L, "ORDER-020", customer);
        Product firstProduct = createProduct(100L);
        Product secondProduct = createProduct(200L);
        Product thirdProduct = createProduct(300L);

        OrderItem secondOrderItem = createOrderItem(2000L, secondOrder, secondProduct, 3);
        OrderItem firstOrderFirstItem = createOrderItem(1000L, firstOrder, firstProduct, 2);
        OrderItem firstOrderSecondItem = createOrderItem(1001L, firstOrder, thirdProduct, 1);

        when(customerRepository.findByIdAndActiveTrue(CUSTOMER_ID))
                .thenReturn(Optional.of(customer));
        when(orderRepository.findAllByCustomerId(eq(CUSTOMER_ID), any()))
                .thenReturn(createPage(List.of(firstOrder, secondOrder), 0, 20));
        when(orderItemRepository.findAllByOrderIds(anyCollection()))
                .thenReturn(List.of(
                        secondOrderItem,
                        firstOrderFirstItem,
                        firstOrderSecondItem
                ));

        PageResponse<OrderResponse> response =
                orderService.getAll(CUSTOMER_ID, 0, 20);

        assertThat(response.content().get(0).items())
                .extracting("id")
                .containsExactly(
                        firstOrderFirstItem.getId(),
                        firstOrderSecondItem.getId()
                );
        assertThat(response.content().get(1).items())
                .extracting("id")
                .containsExactly(secondOrderItem.getId());

        verify(orderItemRepository, times(1))
                .findAllByOrderIds(List.of(firstOrder.getId(), secondOrder.getId()));
        verify(orderItemRepository, never())
                .findAllByOrderIdOrderByIdAsc(anyLong());
    }

    @Test
    void getAll_shouldRejectInvalidPagination() {
        assertThatThrownBy(() -> orderService.getAll(CUSTOMER_ID, -1, 20))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage("Page number cannot be negative");

        assertThatThrownBy(() -> orderService.getAll(CUSTOMER_ID, 0, 0))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage("Page size must be between 1 and 100");

        assertThatThrownBy(() -> orderService.getAll(CUSTOMER_ID, 0, 101))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage("Page size must be between 1 and 100");

        verifyNoInteractions(customerRepository);
        verifyNoInteractions(orderRepository);
        verifyNoInteractions(orderItemRepository);
    }

    private Page<Order> createPage(
            List<Order> orders,
            int page,
            int size
    ) {
        return new PageImpl<>(
                orders,
                PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "createdAt")
                ),
                orders.size()
        );
    }

    private Customer createCustomer() {
        return Customer.builder()
                .id(CUSTOMER_ID)
                .firstName("Test")
                .lastName("Customer")
                .email("test.customer@example.com")
                .phone("5551112233")
                .active(true)
                .build();
    }

    private Order createOrder(
            Long id,
            String orderNumber,
            Customer customer
    ) {
        return Order.builder()
                .id(id)
                .orderNumber(orderNumber)
                .customer(customer)
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(new BigDecimal("100.00"))
                .recipientName("Test Customer")
                .recipientPhone("5551112233")
                .shippingAddressLine("Test Address")
                .shippingCity("Istanbul")
                .shippingDistrict("Kadikoy")
                .shippingPostalCode("34000")
                .shippingCountry("Turkey")
                .build();
    }

    private Product createProduct(Long id) {
        return Product.builder()
                .id(id)
                .name("Product " + id)
                .sku("SKU-" + id)
                .price(new BigDecimal("10.00"))
                .active(true)
                .build();
    }

    private OrderItem createOrderItem(
            Long id,
            Order order,
            Product product,
            int quantity
    ) {
        return OrderItem.builder()
                .id(id)
                .order(order)
                .product(product)
                .productName(product.getName())
                .productSku(product.getSku())
                .unitPrice(product.getPrice())
                .quantity(quantity)
                .lineTotal(
                        product.getPrice()
                                .multiply(BigDecimal.valueOf(quantity))
                )
                .build();
    }
}
