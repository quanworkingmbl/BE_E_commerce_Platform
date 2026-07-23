package com.ecommerce.module.order.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.order.dto.CheckoutRequest;
import com.ecommerce.module.order.dto.OrderDetailResponse;
import com.ecommerce.module.order.dto.OrderSummaryResponse;
import com.ecommerce.module.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    @Operation(summary = "Checkout cart and create order")
    public ApiResponse<OrderDetailResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ApiResponse.ok(orderService.checkout(request), "Order created");
    }

    @GetMapping
    @Operation(summary = "List my orders")
    public ApiResponse<PageResponse<OrderSummaryResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(orderService.listUserOrders(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get my order detail")
    public ApiResponse<OrderDetailResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getUserOrder(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel my order")
    public ApiResponse<OrderDetailResponse> cancel(@PathVariable Long id) {
        return ApiResponse.ok(orderService.cancelUserOrder(id), "Order cancelled");
    }
}
