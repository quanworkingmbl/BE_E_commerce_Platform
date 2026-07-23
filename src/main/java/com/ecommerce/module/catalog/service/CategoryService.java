package com.ecommerce.module.catalog.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.common.util.SlugUtils;
import com.ecommerce.module.catalog.dto.CategoryRequest;
import com.ecommerce.module.catalog.dto.CategoryResponse;
import com.ecommerce.module.catalog.entity.Category;
import com.ecommerce.module.catalog.mapper.CatalogMapper;
import com.ecommerce.module.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getTree(boolean activeOnly) {
        return categoryRepository.findByParentIsNullOrderBySortOrderAsc().stream()
                .filter(c -> !activeOnly || c.isActive())
                .map(c -> buildTree(c, activeOnly))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Category not found"));
        return CatalogMapper.toCategory(category, List.of());
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = Category.builder()
                .name(request.getName())
                .slug(SlugUtils.uniqueSlug(request.getName(), categoryRepository::existsBySlug))
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .active(request.getActive() == null || request.getActive())
                .build();
        if (request.getParentId() != null) {
            category.setParent(categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Parent category not found")));
        }
        return CatalogMapper.toCategory(categoryRepository.save(category), List.of());
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Category not found"));
        category.setName(request.getName());
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }
        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Category cannot be its own parent");
            }
            category.setParent(categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Parent category not found")));
        } else {
            category.setParent(null);
        }
        return CatalogMapper.toCategory(categoryRepository.save(category), List.of());
    }

    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Category not found"));
        if (!categoryRepository.findByParentIdOrderBySortOrderAsc(id).isEmpty()) {
            throw new BusinessException(ErrorCode.CONFLICT, "Cannot delete category with children");
        }
        categoryRepository.delete(category);
    }

    private CategoryResponse buildTree(Category category, boolean activeOnly) {
        List<CategoryResponse> children = categoryRepository.findByParentIdOrderBySortOrderAsc(category.getId())
                .stream()
                .filter(c -> !activeOnly || c.isActive())
                .map(c -> buildTree(c, activeOnly))
                .toList();
        return CatalogMapper.toCategory(category, children);
    }
}
