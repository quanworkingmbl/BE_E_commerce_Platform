package com.ecommerce.module.catalog.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class VariantResponse {
    private Long id;
    private String sku;
    private String size;
    private String color;
    private BigDecimal price;
    private BigDecimal comparePrice;
    private BigDecimal weight;
    private int stockQuantity;
    private boolean active;
}
