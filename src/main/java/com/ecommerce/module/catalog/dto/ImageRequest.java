package com.ecommerce.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ImageRequest {
    @NotBlank
    private String url;
    private String altText;
    private Integer sortOrder;
    private Boolean primary;
}
