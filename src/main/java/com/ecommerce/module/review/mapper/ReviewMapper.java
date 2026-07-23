package com.ecommerce.module.review.mapper;

import com.ecommerce.module.review.dto.ReviewSummaryResponse;
import com.ecommerce.module.review.entity.Review;

public final class ReviewMapper {

    private ReviewMapper() {
    }

    public static ReviewSummaryResponse toSummary(Review review) {
        return ReviewSummaryResponse.builder()
                .id(review.getId())
                .productId(review.getProduct().getId())
                .productName(review.getProduct().getName())
                .orderId(review.getOrder().getId())
                .orderNumber(review.getOrder().getOrderNumber())
                .customerEmail(review.getUser().getEmail())
                .customerName(review.getUser().getFullName())
                .rating(review.getRating())
                .content(review.getContent())
                .status(review.getStatus().name())
                .adminNote(review.getAdminNote())
                .createdAt(review.getCreatedAt())
                .moderatedAt(review.getModeratedAt())
                .build();
    }
}
