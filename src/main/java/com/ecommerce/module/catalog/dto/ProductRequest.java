package com.ecommerce.module.catalog.dto;

import com.ecommerce.module.catalog.enums.ProductStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ProductRequest {
    @NotBlank
    @Size(max = 255)
    private String name;

    @Size(max = 10000)
    private String description;

    private Long categoryId;
    private Long brandId;
    private ProductStatus status;

    @NotEmpty
    @Valid
    private List<VariantRequest> variants;

    @Valid
    private List<ImageRequest> images;
}
