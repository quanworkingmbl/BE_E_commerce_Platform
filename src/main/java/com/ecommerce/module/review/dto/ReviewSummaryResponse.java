package com.ecommerce.module.review.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ReviewSummaryResponse {
    Long id;
    Long productId;
    String productName;
    Long orderId;
    String orderNumber;
    String customerEmail;
    String customerName;
    int rating;
    String content;
    String status;
    String adminNote;
    Instant createdAt;
    Instant moderatedAt;
}
