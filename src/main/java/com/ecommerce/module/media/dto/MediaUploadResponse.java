package com.ecommerce.module.media.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MediaUploadResponse {
    private String url;
    private String filename;
    private long size;
}
