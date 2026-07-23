package com.ecommerce.module.promotion.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.promotion.dto.CouponValidateRequest;
import com.ecommerce.module.promotion.dto.CouponValidateResponse;
import com.ecommerce.module.promotion.service.PromotionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Tag(name = "Promotions")
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping("/validate")
    @Operation(summary = "Validate coupon code")
    public ApiResponse<CouponValidateResponse> validate(@Valid @RequestBody CouponValidateRequest request) {
        return ApiResponse.ok(promotionService.validate(request));
    }
}
