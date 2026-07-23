package com.ecommerce.module.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class VariantRequest {
    @NotBlank
    private String sku;
    private String size;
    private String color;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal price;

    private BigDecimal comparePrice;
    private BigDecimal weight;
    private Integer stockQuantity;
    private Boolean active;
}
