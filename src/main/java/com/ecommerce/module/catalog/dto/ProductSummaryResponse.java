package com.ecommerce.module.catalog.dto;

import com.ecommerce.module.catalog.enums.ProductStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class ProductSummaryResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private ProductStatus status;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private String primaryImageUrl;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Instant createdAt;
}
