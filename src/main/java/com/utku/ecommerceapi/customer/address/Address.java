package com.utku.ecommerceapi.customer.address;

import com.utku.ecommerceapi.common.entity.BaseEntity;
import com.utku.ecommerceapi.customer.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Entity
@Table(name = "addresses")
@SuperBuilder
public class Address extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(name = "recipient_name", nullable = false, length = 200)
    private String recipientName;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(name = "address_line", nullable = false, length = 500)
    private String addressLine;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false)
    private boolean active;

    public void updateDetails(
            String title,
            String recipientName,
            String phone,
            String addressLine,
            String city,
            String district,
            String postalCode,
            String country
    ) {
        this.title = title;
        this.recipientName = recipientName;
        this.phone = phone;
        this.addressLine = addressLine;
        this.city = city;
        this.district = district;
        this.postalCode = postalCode;
        this.country = country;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }


}
