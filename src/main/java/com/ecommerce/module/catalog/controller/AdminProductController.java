package com.ecommerce.module.catalog.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.catalog.dto.ProductDetailResponse;
import com.ecommerce.module.catalog.dto.ProductRequest;
import com.ecommerce.module.catalog.dto.ProductSummaryResponse;
import com.ecommerce.module.catalog.enums.ProductStatus;
import com.ecommerce.module.catalog.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/catalog/products")
@RequiredArgsConstructor
@Tag(name = "Admin Products")
public class AdminProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "List products (admin)")
    public ApiResponse<PageResponse<ProductSummaryResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String search
    ) {
        return ApiResponse.ok(productService.listAdmin(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")),
                status, categoryId, brandId, search));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDetailResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(productService.getByIdAdmin(id));
    }

    @PostMapping
    public ApiResponse<ProductDetailResponse> create(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.create(request), "Product created");
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductDetailResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.update(id, request), "Product updated");
    }

    @PatchMapping("/{id}/archive")
    public ApiResponse<Void> archive(@PathVariable Long id) {
        productService.archive(id);
        return ApiResponse.ok(null, "Product archived");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.ok(null, "Product deleted");
    }
}
