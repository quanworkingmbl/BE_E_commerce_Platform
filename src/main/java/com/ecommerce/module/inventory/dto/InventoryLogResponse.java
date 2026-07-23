package com.ecommerce.module.inventory.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class InventoryLogResponse {

    private Long id;
    private String logType;
    private int quantity;
    private int stockBefore;
    private int stockAfter;
    private String note;
    private String createdByEmail;
    private Instant createdAt;
}
