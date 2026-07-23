package com.ecommerce.module.cart.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CartItemResponse {

    private Long id;
    private Long variantId;
    private String sku;
    private String productName;
    private String productSlug;
    private String imageUrl;
    private String size;
    private String color;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;
    private int availableStock;
}
