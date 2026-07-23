package com.ecommerce.module.review.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.review.dto.ModerateReviewRequest;
import com.ecommerce.module.review.dto.ReviewSummaryResponse;
import com.ecommerce.module.review.enums.ReviewStatus;
import com.ecommerce.module.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ApiResponse<PageResponse<ReviewSummaryResponse>> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) ReviewStatus status,
            @RequestParam(required = false) String search) {
        return ApiResponse.ok(reviewService.listAdmin(status, search, pageable));
    }

    @PatchMapping("/{id}/moderate")
    public ApiResponse<ReviewSummaryResponse> moderate(
            @PathVariable Long id,
            @Valid @RequestBody ModerateReviewRequest request) {
        return ApiResponse.ok(reviewService.moderateReview(id, request));
    }
}
