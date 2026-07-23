package com.ecommerce.module.report.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class TopProductItem {
    String productName;
    String sku;
    long quantitySold;
    BigDecimal revenue;
}
