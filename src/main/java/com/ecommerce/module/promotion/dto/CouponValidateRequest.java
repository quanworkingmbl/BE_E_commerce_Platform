package com.ecommerce.module.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponValidateRequest {

    @NotBlank
    private String code;

    @NotNull
    private BigDecimal orderAmount;
}
