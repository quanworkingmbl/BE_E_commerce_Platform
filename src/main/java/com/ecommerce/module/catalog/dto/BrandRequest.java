package com.ecommerce.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BrandRequest {
    @NotBlank
    @Size(max = 255)
    private String name;

    @Size(max = 500)
    private String logoUrl;

    private Boolean active;
}
