package com.ecommerce.module.catalog.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.catalog.dto.BrandRequest;
import com.ecommerce.module.catalog.dto.BrandResponse;
import com.ecommerce.module.catalog.service.BrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/catalog/brands")
@RequiredArgsConstructor
@Tag(name = "Admin Brands")
public class AdminBrandController {

    private final BrandService brandService;

    @GetMapping
    @Operation(summary = "List brands")
    public ApiResponse<PageResponse<BrandResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(brandService.list(PageRequest.of(page, size, Sort.by("name")), null));
    }

    @GetMapping("/{id}")
    public ApiResponse<BrandResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(brandService.getById(id));
    }

    @PostMapping
    public ApiResponse<BrandResponse> create(@Valid @RequestBody BrandRequest request) {
        return ApiResponse.ok(brandService.create(request), "Brand created");
    }

    @PutMapping("/{id}")
    public ApiResponse<BrandResponse> update(@PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        return ApiResponse.ok(brandService.update(id, request), "Brand updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        brandService.delete(id);
        return ApiResponse.ok(null, "Brand deleted");
    }
}
