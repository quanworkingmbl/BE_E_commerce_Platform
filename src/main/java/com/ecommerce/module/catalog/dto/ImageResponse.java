package com.ecommerce.module.catalog.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageResponse {
    private Long id;
    private String url;
    private String altText;
    private int sortOrder;
    private boolean primary;
}
