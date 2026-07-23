package com.ecommerce.module.shipping.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.shipping.dto.ShippingMethodResponse;
import com.ecommerce.module.shipping.service.ShippingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping")
public class ShippingController {

    private final ShippingService shippingService;

    @GetMapping("/methods")
    @Operation(summary = "List active shipping methods")
    public ApiResponse<List<ShippingMethodResponse>> listMethods() {
        return ApiResponse.ok(shippingService.listActive());
    }
}
