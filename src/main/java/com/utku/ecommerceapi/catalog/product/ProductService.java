package com.utku.ecommerceapi.catalog.product;


import com.utku.ecommerceapi.catalog.brand.Brand;
import com.utku.ecommerceapi.catalog.brand.BrandRepository;
import com.utku.ecommerceapi.catalog.brand.exceptions.BrandNotFoundException;
import com.utku.ecommerceapi.catalog.category.Category;
import com.utku.ecommerceapi.catalog.category.CategoryRepository;
import com.utku.ecommerceapi.catalog.category.exceptions.CategoryNotFoundException;
import com.utku.ecommerceapi.catalog.product.dto.CreateProductRequest;
import com.utku.ecommerceapi.catalog.product.dto.ProductResponse;
import com.utku.ecommerceapi.catalog.product.dto.UpdateProductRequest;
import com.utku.ecommerceapi.catalog.product.exceptions.DuplicateProductSkuException;
import com.utku.ecommerceapi.common.exception.InvalidRequestParameterException;
import com.utku.ecommerceapi.inventory.exceptions.InventoryNotFoundException;
import com.utku.ecommerceapi.catalog.product.exceptions.ProductionNotFoundException;
import com.utku.ecommerceapi.common.dto.PageResponse;
import com.utku.ecommerceapi.inventory.Inventory;
import com.utku.ecommerceapi.inventory.InvertoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final InvertoryRepository inventoryRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "price",
            "createdAt"
    );

    public PageResponse<ProductResponse> getAll(
            int page,
            int size,
            String sortBy,
            Sort.Direction sortDirection
    ) {

        validatePagination(page, size);
        validateSortField(sortBy);

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        Page<Product> productPage = productRepository.findAllByActiveTrue(pageable);

        if (productPage.isEmpty()) {
            return new PageResponse<>(
                    List.of(),
                    productPage.getNumber(),
                    productPage.getSize(),
                    productPage.getTotalElements(),
                    productPage.getTotalPages(),
                    productPage.isFirst(),
                    productPage.isLast()
            );
        }

        List<Long> productIds = productPage.getContent().stream().map(Product::getId).toList();

        Map<Long, Inventory> inventoryByProductId = inventoryRepository
                .findAllByProductIdIn(productIds)
                .stream()
                .collect(Collectors.toMap(
                        inventory ->
                                inventory.getProduct().getId(),
                        Function.identity()
                ));

        List<ProductResponse> content = productPage
                .getContent()
                .stream()
                .map(product -> {
                    Inventory inventory =
                            inventoryByProductId.get(product.getId());

                    if (inventory == null) {
                        throw new InventoryNotFoundException(
                                product.getId()
                        );
                    }

                    return productMapper.toResponse(
                            product,
                            inventory
                    );
                })
                .toList();
        return new PageResponse<>(
                content,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isFirst(),
                productPage.isLast()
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

    private void validateSortField(String sortField) {
        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new InvalidRequestParameterException("Invalid sort field. Allowed fields: " + ALLOWED_SORT_FIELDS);
        }
    }


    public ProductResponse getById(Long id) {

        Product product = findActiveProduct(id);

        Inventory inventory = findActiveInvertory(id);

        return productMapper.toResponse(product, inventory);

    }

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

    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = findActiveProduct(id);
        Category category = findActiveCategory(request.categoryId());
        Brand brand = findActiveBrand(request.brandId());
        Inventory inventory = findActiveInvertory(product.getId());

        product.updateDetails(
                normalizeRequiredText(request.name()),
                normalizeDescription(request.description()),
                request.price(),
                category,
                brand
        );
        productRepository.flush();
        return productMapper.toResponse(product, inventory);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findActiveProduct(id);
        product.deactivate();
    }


    private Product findActiveProduct(Long id) {
        return productRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ProductionNotFoundException(id)
                );
    }

    private Inventory findActiveInvertory(Long productId) {

        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() ->
                        new ProductionNotFoundException(productId)
                );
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
