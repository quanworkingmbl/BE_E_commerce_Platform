package com.ecommerce.module.catalog.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private String slug;
    private Long parentId;
    private int sortOrder;
    private boolean active;
    private List<CategoryResponse> children;
}
