package com.ecommerce.module.returnrequest.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class ReturnSummaryResponse {
    Long id;
    Long orderId;
    String orderNumber;
    String customerEmail;
    String customerName;
    String status;
    String reason;
    String adminNote;
    BigDecimal refundAmount;
    Instant createdAt;
    Instant updatedAt;
}
