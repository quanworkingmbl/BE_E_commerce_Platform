package com.ecommerce.module.order.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.order.dto.OrderDetailResponse;
import com.ecommerce.module.order.dto.OrderSummaryResponse;
import com.ecommerce.module.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
@Tag(name = "Admin Orders")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "List orders (admin)")
    public ApiResponse<PageResponse<OrderSummaryResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        Instant from = dateFrom != null ? dateFrom.atStartOfDay().toInstant(ZoneOffset.UTC) : null;
        Instant to = dateTo != null ? dateTo.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC) : null;
        return ApiResponse.ok(orderService.listAdminOrders(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")),
                status, search, from, to));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getAdminOrder(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status")
    public ApiResponse<OrderDetailResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ApiResponse.ok(orderService.updateAdminStatus(id, request), "Status updated");
    }
}
