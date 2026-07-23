package com.ecommerce.module.review.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.review.dto.CreateReviewRequest;
import com.ecommerce.module.review.dto.ReviewSummaryResponse;
import com.ecommerce.module.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ApiResponse<ReviewSummaryResponse> create(@Valid @RequestBody CreateReviewRequest request) {
        return ApiResponse.ok(reviewService.createReview(request));
    }
}
