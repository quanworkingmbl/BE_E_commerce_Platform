package com.ecommerce.module.shipping.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ShippingMethodResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private BigDecimal baseFee;
    private BigDecimal feePerKg;
    private Integer estimatedDays;
}
