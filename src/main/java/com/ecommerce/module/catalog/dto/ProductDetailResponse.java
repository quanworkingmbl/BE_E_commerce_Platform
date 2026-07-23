package com.ecommerce.module.catalog.dto;

import com.ecommerce.module.catalog.enums.ProductStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ProductDetailResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private ProductStatus status;
    private CategoryResponse category;
    private BrandResponse brand;
    private List<VariantResponse> variants;
    private List<ImageResponse> images;
    private Instant createdAt;
    private Instant updatedAt;
}
