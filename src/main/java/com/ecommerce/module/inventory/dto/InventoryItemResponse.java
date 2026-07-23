package com.ecommerce.module.inventory.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventoryItemResponse {

    private Long variantId;
    private String sku;
    private String productName;
    private String size;
    private String color;
    private int stockQuantity;
    private int lowStockThreshold;
    private boolean lowStock;
}
