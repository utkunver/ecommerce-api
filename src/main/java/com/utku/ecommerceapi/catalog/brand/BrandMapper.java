package com.utku.ecommerceapi.catalog.brand;

import com.utku.ecommerceapi.catalog.brand.dto.BrandResponse;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public BrandResponse toResponse(Brand brand) {
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.isActive(),
                brand.getCreatedAt(),
                brand.getUpdatedAt()
        );
    }

}
