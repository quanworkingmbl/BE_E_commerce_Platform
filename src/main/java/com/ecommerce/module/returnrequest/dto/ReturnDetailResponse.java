package com.ecommerce.module.returnrequest.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Value
@Builder
public class ReturnDetailResponse {
    Long id;
    Long orderId;
    String orderNumber;
    String customerEmail;
    String customerName;
    String status;
    String reason;
    String adminNote;
    BigDecimal refundAmount;
    List<ReturnItemResponse> items;
    Instant createdAt;
    Instant updatedAt;

    @Value
    @Builder
    public static class ReturnItemResponse {
        Long orderItemId;
        String productName;
        String sku;
        int quantity;
        String itemReason;
    }
}
