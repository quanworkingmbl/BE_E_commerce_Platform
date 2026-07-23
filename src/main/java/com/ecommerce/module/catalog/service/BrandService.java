package com.ecommerce.module.catalog.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.common.util.SlugUtils;
import com.ecommerce.module.catalog.dto.BrandRequest;
import com.ecommerce.module.catalog.dto.BrandResponse;
import com.ecommerce.module.catalog.entity.Brand;
import com.ecommerce.module.catalog.mapper.CatalogMapper;
import com.ecommerce.module.catalog.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;

    @Transactional(readOnly = true)
    public PageResponse<BrandResponse> list(Pageable pageable, Boolean activeOnly) {
        Page<Brand> page = activeOnly != null && activeOnly
                ? brandRepository.findAll((root, query, cb) -> cb.isTrue(root.get("active")), pageable)
                : brandRepository.findAll(pageable);
        return toPage(page);
    }

    @Transactional(readOnly = true)
    public List<BrandResponse> listAllActive() {
        return brandRepository.findAll((root, query, cb) -> cb.isTrue(root.get("active"))).stream()
                .map(CatalogMapper::toBrand)
                .toList();
    }

    @Transactional(readOnly = true)
    public BrandResponse getById(Long id) {
        return CatalogMapper.toBrand(findBrand(id));
    }

    @Transactional
    public BrandResponse create(BrandRequest request) {
        Brand brand = Brand.builder()
                .name(request.getName())
                .slug(SlugUtils.uniqueSlug(request.getName(), brandRepository::existsBySlug))
                .logoUrl(request.getLogoUrl())
                .active(request.getActive() == null || request.getActive())
                .build();
        return CatalogMapper.toBrand(brandRepository.save(brand));
    }

    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = findBrand(id);
        brand.setName(request.getName());
        brand.setLogoUrl(request.getLogoUrl());
        if (request.getActive() != null) {
            brand.setActive(request.getActive());
        }
        return CatalogMapper.toBrand(brandRepository.save(brand));
    }

    @Transactional
    public void delete(Long id) {
        brandRepository.delete(findBrand(id));
    }

    Brand findBrand(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Brand not found"));
    }

    private PageResponse<BrandResponse> toPage(Page<Brand> page) {
        return PageResponse.<BrandResponse>builder()
                .content(page.getContent().stream().map(CatalogMapper::toBrand).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
