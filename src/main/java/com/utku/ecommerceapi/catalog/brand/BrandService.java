package com.utku.ecommerceapi.catalog.brand;

import com.utku.ecommerceapi.catalog.brand.dto.BrandResponse;
import com.utku.ecommerceapi.catalog.brand.dto.CreateBrandRequest;
import com.utku.ecommerceapi.catalog.brand.dto.UpdateBrandRequest;
import com.utku.ecommerceapi.catalog.brand.exceptions.BrandNotFoundException;
import com.utku.ecommerceapi.catalog.brand.exceptions.DuplicateBrandNameException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;


    @Transactional
    public BrandResponse create(CreateBrandRequest request) {

        String normalizedName = normalizeName(request.name());

        validateNameIsUnique(normalizedName);

        Brand brand = Brand.builder()
                .name(normalizedName)
                .active(true)
                .build();

        Brand savedBrand = brandRepository.save(brand);

        return brandMapper.toResponse(savedBrand);

    }

    @Transactional
    public BrandResponse update(Long id, UpdateBrandRequest request) {
        String normalizedName = normalizeName(request.name());
        validateNameIsUniqueForUpdate(normalizedName, id);
        Brand brand = findActiveBrand(id);
        brand.updateName(normalizedName);
        return brandMapper.toResponse(brand);
    }

    @Transactional
    public void delete(Long id) {
        Brand brand = findActiveBrand(id);
        brand.deactivate();
    }


    public List<BrandResponse> getAll() {

        return brandRepository.findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(brandMapper::toResponse)
                .toList();
    }


    public BrandResponse getById(Long id) {
        return brandMapper.toResponse(findActiveBrand(id));
    }


    private Brand findActiveBrand(Long id) {

        return brandRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new BrandNotFoundException(id));

    }

    private void validateNameIsUnique(String name) {

        if (brandRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateBrandNameException(name);
        }

    }

    private void validateNameIsUniqueForUpdate(String name, Long id) {
        if (brandRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateBrandNameException(name);
        }
    }

    private String normalizeName(String name) {
        return name.trim();
    }


}
