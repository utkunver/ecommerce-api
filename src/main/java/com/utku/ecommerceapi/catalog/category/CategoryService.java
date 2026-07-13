package com.utku.ecommerceapi.catalog.category;

import com.utku.ecommerceapi.catalog.category.dto.CategoryResponse;
import com.utku.ecommerceapi.catalog.category.dto.CreateCategoryRequest;
import com.utku.ecommerceapi.catalog.category.dto.UpdateCategoryRequest;
import com.utku.ecommerceapi.catalog.category.exceptions.CategoryNotFoundException;
import com.utku.ecommerceapi.catalog.category.exceptions.DuplicateCategoryException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {


    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;


    @Transactional
    public CategoryResponse create(CreateCategoryRequest request) {

        String normalizedName = normalizeName(request.name());

        validateNameIsUnique(normalizedName);

        Category category = Category.builder()
                .name(normalizedName)
                .active(true)
                .build();

        Category savedSCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(savedSCategory);

    }

    @Transactional
    public CategoryResponse update(Long id, UpdateCategoryRequest request) {
        Category category = findActiveCategory(id);
        String normalizedName = normalizeName(request.name());
        validateNameIsUniqueForUpdate(normalizedName, id);
        category.updateName(normalizedName);
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findActiveCategory(id);
        category.deactivate();
    }

    public List<CategoryResponse> getAll() {

        return categoryRepository.findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public CategoryResponse getById(Long id) {
        return categoryMapper.toResponse(findActiveCategory(id));
    }

    private Category findActiveCategory(Long id) {
        return categoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private void validateNameIsUnique(String name) {

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateCategoryException(name);
        }

    }

    private void validateNameIsUniqueForUpdate(String name, Long id) {

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateCategoryException(name);
        }

    }

    private String normalizeName(String name) {
        return name.trim();
    }


}
