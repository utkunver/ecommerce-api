package com.utku.ecommerceapi.catalog.product;


import com.utku.ecommerceapi.catalog.brand.Brand;
import com.utku.ecommerceapi.catalog.brand.BrandRepository;
import com.utku.ecommerceapi.catalog.brand.exceptions.BrandNotFoundException;
import com.utku.ecommerceapi.catalog.category.Category;
import com.utku.ecommerceapi.catalog.category.CategoryRepository;
import com.utku.ecommerceapi.catalog.category.exceptions.CategoryNotFoundException;
import com.utku.ecommerceapi.catalog.product.dto.CreateProductRequest;
import com.utku.ecommerceapi.catalog.product.dto.ProductResponse;
import com.utku.ecommerceapi.catalog.product.exceptions.DuplicateProductSkuException;
import com.utku.ecommerceapi.common.entity.Inventory;
import com.utku.ecommerceapi.inventory.InvertoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final InvertoryRepository inventoryRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;


    @Transactional
    public ProductResponse create(CreateProductRequest request) {

        Category category = findActiveCategory(request.categoryId());
        Brand brand = findActiveBrand(request.brandId());

        String normalizedSku = normalizeSku(request.sku());
        validateSkuIsUnique(normalizedSku);

        Product product = Product.builder()
                .name(normalizeRequiredText(request.name()))
                .description(normalizeDescription(request.description()))
                .sku(normalizedSku)
                .price(request.price())
                .active(true)
                .category(category)
                .brand(brand)
                .build();

        Product savedProduct = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .totalQuantity(0)
                .reservedQuantity(0)
                .build();

        Inventory savedInventory = inventoryRepository.save(inventory);

        return productMapper.toResponse(savedProduct, savedInventory);

    }


    private Category findActiveCategory(Long categoryId) {
        return categoryRepository
                .findByIdAndActiveTrue(categoryId)
                .orElseThrow(() ->
                        new CategoryNotFoundException(categoryId)
                );
    }

    private Brand findActiveBrand(Long brandId) {
        return brandRepository
                .findByIdAndActiveTrue(brandId)
                .orElseThrow(() ->
                        new BrandNotFoundException(brandId)
                );
    }

    private void validateSkuIsUnique(String sku) {
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateProductSkuException(sku);
        }
    }

    private String normalizeSku(String sku) {
        return sku
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    private String normalizeRequiredText(String value) {
        return value.trim();
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }

        String normalizedDescription = description.trim();

        return normalizedDescription.isBlank()
                ? null
                : normalizedDescription;
    }

}
