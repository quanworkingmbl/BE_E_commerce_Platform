package com.ecommerce.module.report.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LowStockReportItem {
    Long variantId;
    String sku;
    String productName;
    int stockQuantity;
    int lowStockThreshold;
}
