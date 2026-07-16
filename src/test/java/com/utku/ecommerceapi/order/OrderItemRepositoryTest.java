package com.utku.ecommerceapi.order;

import com.utku.ecommerceapi.catalog.brand.Brand;
import com.utku.ecommerceapi.catalog.category.Category;
import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.customer.Customer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.transaction.TestTransaction;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class OrderItemRepositoryTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Test
    void findAllByOrderIds_shouldReturnItemsForAllRequestedOrders() {
        Brand brand = persistBrand();
        Category category = persistCategory();
        Customer customer = persistCustomer();

        Product firstProduct = persistProduct(brand, category, "SKU-100");
        Product secondProduct = persistProduct(brand, category, "SKU-200");
        Product thirdProduct = persistProduct(brand, category, "SKU-300");
        Product unrequestedProduct = persistProduct(brand, category, "SKU-400");

        Order firstOrder = persistOrder(customer, "ORDER-100");
        Order secondOrder = persistOrder(customer, "ORDER-200");
        Order unrequestedOrder = persistOrder(customer, "ORDER-300");

        OrderItem firstOrderFirstItem =
                persistOrderItem(firstOrder, firstProduct, 1);
        OrderItem firstOrderSecondItem =
                persistOrderItem(firstOrder, secondProduct, 2);
        OrderItem secondOrderItem =
                persistOrderItem(secondOrder, thirdProduct, 3);
        OrderItem unrequestedOrderItem =
                persistOrderItem(unrequestedOrder, unrequestedProduct, 4);

        entityManager.flush();
        entityManager.clear();

        List<OrderItem> result = orderItemRepository.findAllByOrderIds(
                List.of(
                        secondOrder.getId(),
                        firstOrder.getId()
                )
        );

        assertThat(result)
                .extracting(OrderItem::getId)
                .containsExactly(
                        firstOrderFirstItem.getId(),
                        firstOrderSecondItem.getId(),
                        secondOrderItem.getId()
                );
        assertThat(result)
                .extracting(item -> item.getOrder()
                        .getId())
                .containsExactly(
                        firstOrder.getId(),
                        firstOrder.getId(),
                        secondOrder.getId()
                );
        assertThat(result)
                .extracting(OrderItem::getId)
                .doesNotContain(unrequestedOrderItem.getId());
        assertThat(result)
                .allSatisfy(item ->
                                    assertThat(
                                            entityManager
                                                    .getEntityManagerFactory()
                                                    .getPersistenceUnitUtil()
                                                    .isLoaded(
                                                            item,
                                                            "product"
                                                    )
                                    ).isTrue()
                );

        TestTransaction.flagForRollback();
        TestTransaction.end();

        assertThat(result)
                .extracting(item -> item.getProduct()
                        .getName())
                .containsExactly(
                        firstProduct.getName(),
                        secondProduct.getName(),
                        thirdProduct.getName()
                );
    }

    private Brand persistBrand() {
        Brand brand = Brand.builder()
                .name("Repository Test Brand")
                .active(true)
                .build();

        entityManager.persist(brand);
        return brand;
    }

    private Category persistCategory() {
        Category category = Category.builder()
                .name("Repository Test Category")
                .active(true)
                .build();

        entityManager.persist(category);
        return category;
    }

    private Customer persistCustomer() {
        Customer customer = Customer.builder()
                .firstName("Repository")
                .lastName("Customer")
                .email("repository.customer@example.com")
                .phone("5550001122")
                .active(true)
                .build();

        entityManager.persist(customer);
        return customer;
    }

    private Product persistProduct(
            Brand brand,
            Category category,
            String sku
    ) {
        Product product = Product.builder()
                .name("Product " + sku)
                .sku(sku)
                .price(new BigDecimal("10.00"))
                .active(true)
                .brand(brand)
                .category(category)
                .build();

        entityManager.persist(product);
        return product;
    }

    private Order persistOrder(
            Customer customer,
            String orderNumber
    ) {
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .customer(customer)
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(new BigDecimal("100.00"))
                .recipientName("Repository Customer")
                .recipientPhone("5550001122")
                .shippingAddressLine("Repository Address")
                .shippingCity("Istanbul")
                .shippingDistrict("Kadikoy")
                .shippingPostalCode("34000")
                .shippingCountry("Turkey")
                .build();

        entityManager.persist(order);
        return order;
    }

    private OrderItem persistOrderItem(
            Order order,
            Product product,
            int quantity
    ) {
        OrderItem orderItem = OrderItem.create(
                order,
                product,
                quantity
        );

        entityManager.persist(orderItem);
        return orderItem;
    }
}
