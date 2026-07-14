package com.utku.ecommerceapi.cart;

import com.utku.ecommerceapi.cart.dto.AddCartItemRequest;
import com.utku.ecommerceapi.cart.dto.CartResponse;
import com.utku.ecommerceapi.cart.dto.UpdateCartItemQuantityRequest;
import com.utku.ecommerceapi.cart.exceptions.CartItemNotFoundException;
import com.utku.ecommerceapi.cart.exceptions.CartNotFoundException;
import com.utku.ecommerceapi.catalog.product.Product;
import com.utku.ecommerceapi.catalog.product.ProductRepository;
import com.utku.ecommerceapi.catalog.product.exceptions.ProductionNotFoundException;
import com.utku.ecommerceapi.customer.Customer;
import com.utku.ecommerceapi.customer.CustomerRepository;
import com.utku.ecommerceapi.customer.exceptions.CustomerNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    @Transactional
    public CartResponse addItem(
            Long customerId,
            AddCartItemRequest request
    ) {
        Customer customer = findActiveCustomer(customerId);
        Product product = findActiveProduct(request.productId());

        Cart cart = findOrCreateCart(customer);

        CartItem existingItem = cartItemRepository
                .findByCartIdAndProductId(
                        cart.getId(),
                        product.getId()
                )
                .orElse(null);

        if (existingItem == null) {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.quantity())
                    .build();

            cartItemRepository.save(newItem);
        } else {
            existingItem.increaseQuantity(request.quantity());
        }

        cartItemRepository.flush();

        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse updateItemQuantity(
            Long customerId,
            Long cartItemId,
            UpdateCartItemQuantityRequest request
    ) {
        findActiveCustomer(customerId);

        Cart cart = findCart(customerId);
        CartItem cartItem = findCartItem(
                cart.getId(),
                cartItemId,
                customerId
        );

        cartItem.changeQuantity(request.quantity());

        cartItemRepository.flush();

        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(
            Long customerId,
            Long cartItemId
    ) {
        findActiveCustomer(customerId);

        Cart cart = findCart(customerId);
        CartItem cartItem = findCartItem(
                cart.getId(),
                cartItemId,
                customerId
        );

        cartItemRepository.delete(cartItem);
        cartItemRepository.flush();

        return buildCartResponse(cart);
    }

    @Transactional
    public void clearCart(Long customerId) {
        findActiveCustomer(customerId);

        Cart cart = findCart(customerId);

        cartItemRepository.deleteAllByCartId(cart.getId());
        cartItemRepository.flush();
    }

    public CartResponse getCart(Long customerId) {
        findActiveCustomer(customerId);

        return cartRepository
                .findByCustomerId(customerId)
                .map(this::buildCartResponse)
                .orElseGet(() ->
                        cartMapper.emptyResponse(customerId)
                );
    }

    private Cart findOrCreateCart(Customer customer) {
        return cartRepository
                .findByCustomerId(customer.getId())
                .orElseGet(() ->
                        cartRepository.save(
                                Cart.builder()
                                        .customer(customer)
                                        .build()
                        )
                );
    }

    private CartItem createCartItem(
            Cart cart,
            Product product
    ) {
        return CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(1)
                .build();
    }

    private Cart findCart(Long customerId) {
        return cartRepository
                .findByCustomerId(customerId)
                .orElseThrow(() ->
                        new CartNotFoundException(customerId)
                );
    }

    private CartItem findCartItem(
            Long cartId,
            Long cartItemId,
            Long customerId
    ) {
        return cartItemRepository
                .findByIdAndCartId(cartItemId, cartId)
                .orElseThrow(() ->
                        new CartItemNotFoundException(
                                cartItemId,
                                customerId
                        )
                );
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItem> cartItems = cartItemRepository
                .findAllByCartIdOrderByCreatedAtAsc(cart.getId());

        return cartMapper.toResponse(cart, cartItems);
    }

    private Customer findActiveCustomer(Long customerId) {
        return customerRepository
                .findByIdAndActiveTrue(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(customerId)
                );
    }

    private Product findActiveProduct(Long productId) {
        return productRepository
                .findByIdAndActiveTrue(productId)
                .orElseThrow(() ->
                        new ProductionNotFoundException(productId)
                );
    }
}