package com.ecommerce.module.promotion.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.promotion.dto.*;
import com.ecommerce.module.promotion.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/promotions")
@RequiredArgsConstructor
@Tag(name = "Admin Promotions")
public class AdminPromotionController {

    private final PromotionService promotionService;

    @GetMapping
    @Operation(summary = "List coupons")
    public ApiResponse<PageResponse<CouponResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.ok(promotionService.list(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")),
                search));
    }

    @GetMapping("/{id}")
    public ApiResponse<CouponResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(promotionService.getById(id));
    }

    @PostMapping
    public ApiResponse<CouponResponse> create(@Valid @RequestBody CouponRequest request) {
        return ApiResponse.ok(promotionService.create(request), "Coupon created");
    }

    @PutMapping("/{id}")
    public ApiResponse<CouponResponse> update(@PathVariable Long id, @Valid @RequestBody CouponRequest request) {
        return ApiResponse.ok(promotionService.update(id, request), "Coupon updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return ApiResponse.ok(null, "Coupon deleted");
    }
}
