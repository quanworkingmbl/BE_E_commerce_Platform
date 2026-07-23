package com.ecommerce.module.catalog.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.common.util.SlugUtils;
import com.ecommerce.module.catalog.dto.*;
import com.ecommerce.module.catalog.entity.Product;
import com.ecommerce.module.catalog.enums.ProductStatus;
import com.ecommerce.module.catalog.mapper.CatalogMapper;
import com.ecommerce.module.catalog.repository.CategoryRepository;
import com.ecommerce.module.catalog.repository.ProductRepository;
import com.ecommerce.module.catalog.repository.ProductVariantRepository;
import com.ecommerce.module.catalog.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductVariantRepository variantRepository;

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> listPublic(
            Pageable pageable,
            Long categoryId,
            Long brandId,
            String search,
            String sort
    ) {
        Specification<Product> spec = ProductSpecifications.withFilters(ProductStatus.ACTIVE, categoryId, brandId, search);
        Page<Product> page = productRepository.findAll(spec, pageable);
        return toSummaryPage(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> listAdmin(
            Pageable pageable,
            ProductStatus status,
            Long categoryId,
            Long brandId,
            String search
    ) {
        Specification<Product> spec = ProductSpecifications.withFilters(status, categoryId, brandId, search);
        Page<Product> page = productRepository.findAll(spec, pageable);
        return toSummaryPage(page);
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getBySlugPublic(String slug) {
        Product product = productRepository.findDetailedBySlug(slug)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Product not found"));
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Product not found");
        }
        return CatalogMapper.toDetail(product);
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getByIdAdmin(Long id) {
        return CatalogMapper.toDetail(findProductWithDetails(id));
    }

    @Transactional
    public ProductDetailResponse create(ProductRequest request) {
        validateSkus(request, null);
        Product product = Product.builder()
                .name(request.getName())
                .slug(SlugUtils.uniqueSlug(request.getName(), productRepository::existsBySlug))
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : ProductStatus.DRAFT)
                .build();
        applyRelations(product, request);
        CatalogMapper.applyVariants(product, request.getVariants());
        CatalogMapper.applyImages(product, request.getImages());
        return CatalogMapper.toDetail(productRepository.save(product));
    }

    @Transactional
    public ProductDetailResponse update(Long id, ProductRequest request) {
        validateSkus(request, id);
        Product product = findProductWithDetails(id);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }
        applyRelations(product, request);
        CatalogMapper.applyVariants(product, request.getVariants());
        CatalogMapper.applyImages(product, request.getImages());
        return CatalogMapper.toDetail(productRepository.save(product));
    }

    @Transactional
    public void archive(Long id) {
        Product product = findProductWithDetails(id);
        product.setStatus(ProductStatus.ARCHIVED);
        productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(findProductWithDetails(id));
    }

    private void applyRelations(Product product, ProductRequest request) {
        if (request.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Category not found")));
        } else {
            product.setCategory(null);
        }
        if (request.getBrandId() != null) {
            product.setBrand(brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Brand not found")));
        } else {
            product.setBrand(null);
        }
    }

    private void validateSkus(ProductRequest request, Long productId) {
        for (VariantRequest variant : request.getVariants()) {
            boolean exists = variantRepository.existsBySku(variant.getSku());
            if (exists && productId == null) {
                throw new BusinessException(ErrorCode.CONFLICT, "SKU already exists: " + variant.getSku());
            }
        }
    }

    private Product findProductWithDetails(Long id) {
        return productRepository.findDetailedById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Product not found"));
    }

    private PageResponse<ProductSummaryResponse> toSummaryPage(Page<Product> page) {
        return PageResponse.<ProductSummaryResponse>builder()
                .content(page.getContent().stream().map(CatalogMapper::toSummary).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
