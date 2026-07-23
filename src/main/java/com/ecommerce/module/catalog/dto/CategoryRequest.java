package com.ecommerce.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank
    @Size(max = 255)
    private String name;

    private Long parentId;

    private Integer sortOrder;
    private Boolean active;
}
