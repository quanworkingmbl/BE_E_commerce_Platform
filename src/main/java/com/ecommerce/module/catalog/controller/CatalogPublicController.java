package com.ecommerce.module.catalog.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.catalog.dto.*;
import com.ecommerce.module.catalog.service.BrandService;
import com.ecommerce.module.catalog.service.CategoryService;
import com.ecommerce.module.catalog.service.ProductService;
import com.ecommerce.module.review.dto.ProductReviewsResponse;
import com.ecommerce.module.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
@Tag(name = "Catalog Public")
public class CatalogPublicController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final ReviewService reviewService;

    @GetMapping("/products")
    @Operation(summary = "List active products")
    public ApiResponse<PageResponse<ProductSummaryResponse>> listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        Sort sortSpec = parseSort(sort);
        return ApiResponse.ok(productService.listPublic(
                PageRequest.of(page, size, sortSpec), categoryId, brandId, search, sort));
    }

    @GetMapping("/products/{slug}")
    @Operation(summary = "Product detail by slug")
    public ApiResponse<ProductDetailResponse> getProduct(@PathVariable String slug) {
        return ApiResponse.ok(productService.getBySlugPublic(slug));
    }

    @GetMapping("/categories")
    @Operation(summary = "Category tree")
    public ApiResponse<List<CategoryResponse>> getCategories() {
        return ApiResponse.ok(categoryService.getTree(true));
    }

    @GetMapping("/brands")
    @Operation(summary = "Active brands")
    public ApiResponse<List<BrandResponse>> getBrands() {
        return ApiResponse.ok(brandService.listAllActive());
    }

    @GetMapping("/product-reviews/{productId}")
    @Operation(summary = "Approved product reviews")
    public ApiResponse<ProductReviewsResponse> getProductReviews(
            @PathVariable Long productId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(reviewService.getProductReviews(
                productId, rating, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        if (parts.length == 2) {
            return Sort.by(Sort.Direction.fromString(parts[1]), parts[0]);
        }
        return Sort.by(Sort.Direction.DESC, "createdAt");
    }
}
