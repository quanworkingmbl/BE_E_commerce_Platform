package com.ecommerce.module.inventory.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ThresholdUpdateRequest {

    @Min(0)
    private int lowStockThreshold;
}
