package com.utku.ecommerceapi.cart;

import com.utku.ecommerceapi.common.entity.BaseEntity;
import com.utku.ecommerceapi.customer.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Getter
@SuperBuilder
@Table(name = "carts")
public class Cart extends BaseEntity {


    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, unique = true)
    private Customer customer;

}
