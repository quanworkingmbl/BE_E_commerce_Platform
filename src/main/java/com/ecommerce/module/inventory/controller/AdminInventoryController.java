package com.ecommerce.module.inventory.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.inventory.dto.*;
import com.ecommerce.module.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@RequiredArgsConstructor
@Tag(name = "Admin Inventory")
public class AdminInventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @Operation(summary = "List inventory by variant")
    public ApiResponse<PageResponse<InventoryItemResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean lowStockOnly
    ) {
        return ApiResponse.ok(inventoryService.list(
                PageRequest.of(page, size, Sort.by("id")),
                search,
                lowStockOnly));
    }

    @GetMapping("/{variantId}/logs")
    @Operation(summary = "Inventory logs for variant")
    public ApiResponse<PageResponse<InventoryLogResponse>> logs(
            @PathVariable Long variantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(inventoryService.getLogs(
                variantId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @PostMapping("/{variantId}/stock-in")
    @Operation(summary = "Stock in (nhập kho)")
    public ApiResponse<InventoryItemResponse> stockIn(
            @PathVariable Long variantId,
            @Valid @RequestBody StockInRequest request
    ) {
        return ApiResponse.ok(inventoryService.stockIn(variantId, request), "Stock updated");
    }

    @PatchMapping("/{variantId}/threshold")
    @Operation(summary = "Update low stock threshold")
    public ApiResponse<InventoryItemResponse> updateThreshold(
            @PathVariable Long variantId,
            @Valid @RequestBody ThresholdUpdateRequest request
    ) {
        return ApiResponse.ok(inventoryService.updateThreshold(variantId, request), "Threshold updated");
    }
}
