package com.ecommerce.module.review.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Value
@Builder
public class ProductReviewsResponse {

    Stats stats;
    List<Item> reviews;
    int page;
    int size;
    long totalElements;
    int totalPages;

    @Value
    @Builder
    public static class Stats {
        long totalReviews;
        double avgRating;
        Map<String, Long> ratingDistribution;
    }

    @Value
    @Builder
    public static class Item {
        Long id;
        int rating;
        String content;
        String customerName;
        Instant createdAt;
    }
}
