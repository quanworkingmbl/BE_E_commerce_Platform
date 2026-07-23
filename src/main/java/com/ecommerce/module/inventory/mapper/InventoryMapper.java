package com.ecommerce.module.inventory.mapper;

import com.ecommerce.module.catalog.entity.ProductVariant;
import com.ecommerce.module.inventory.dto.InventoryItemResponse;
import com.ecommerce.module.inventory.dto.InventoryLogResponse;
import com.ecommerce.module.inventory.entity.InventoryLog;

public final class InventoryMapper {

    private InventoryMapper() {
    }

    public static InventoryItemResponse toItemResponse(ProductVariant variant) {
        int stock = variant.getStockQuantity();
        int threshold = variant.getLowStockThreshold();
        return InventoryItemResponse.builder()
                .variantId(variant.getId())
                .sku(variant.getSku())
                .productName(variant.getProduct().getName())
                .size(variant.getSize())
                .color(variant.getColor())
                .stockQuantity(stock)
                .lowStockThreshold(threshold)
                .lowStock(stock <= threshold)
                .build();
    }

    public static InventoryLogResponse toLogResponse(InventoryLog log) {
        return InventoryLogResponse.builder()
                .id(log.getId())
                .logType(log.getLogType().name())
                .quantity(log.getQuantity())
                .stockBefore(log.getStockBefore())
                .stockAfter(log.getStockAfter())
                .note(log.getNote())
                .createdByEmail(log.getCreatedBy() != null ? log.getCreatedBy().getEmail() : null)
                .createdAt(log.getCreatedAt())
                .build();
    }
}
