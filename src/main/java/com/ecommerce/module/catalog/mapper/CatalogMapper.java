package com.ecommerce.module.catalog.mapper;

import com.ecommerce.module.catalog.dto.*;
import com.ecommerce.module.catalog.entity.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class CatalogMapper {

    private CatalogMapper() {
    }

    public static CategoryResponse toCategory(Category category, List<CategoryResponse> children) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .sortOrder(category.getSortOrder())
                .active(category.isActive())
                .children(children)
                .build();
    }

    public static BrandResponse toBrand(Brand brand) {
        return BrandResponse.builder()
                .id(brand.getId())
                .name(brand.getName())
                .slug(brand.getSlug())
                .logoUrl(brand.getLogoUrl())
                .active(brand.isActive())
                .build();
    }

    public static ProductSummaryResponse toSummary(Product product) {
        BigDecimal minPrice = product.getVariants().stream()
                .filter(ProductVariant::isActive)
                .map(ProductVariant::getPrice)
                .min(Comparator.naturalOrder())
                .orElse(null);
        BigDecimal maxPrice = product.getVariants().stream()
                .filter(ProductVariant::isActive)
                .map(ProductVariant::getPrice)
                .max(Comparator.naturalOrder())
                .orElse(null);
        String primaryImage = product.getImages().stream()
                .filter(ProductImage::isPrimary)
                .map(ProductImage::getUrl)
                .findFirst()
                .orElse(product.getImages().stream().findFirst().map(ProductImage::getUrl).orElse(null));

        return ProductSummaryResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .status(product.getStatus())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .brandId(product.getBrand() != null ? product.getBrand().getId() : null)
                .brandName(product.getBrand() != null ? product.getBrand().getName() : null)
                .primaryImageUrl(primaryImage)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .createdAt(product.getCreatedAt())
                .build();
    }

    public static ProductDetailResponse toDetail(Product product) {
        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .status(product.getStatus())
                .category(product.getCategory() != null
                        ? toCategory(product.getCategory(), List.of()) : null)
                .brand(product.getBrand() != null ? toBrand(product.getBrand()) : null)
                .variants(product.getVariants().stream().map(CatalogMapper::toVariant).toList())
                .images(product.getImages().stream().map(CatalogMapper::toImage).toList())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public static VariantResponse toVariant(ProductVariant variant) {
        return VariantResponse.builder()
                .id(variant.getId())
                .sku(variant.getSku())
                .size(variant.getSize())
                .color(variant.getColor())
                .price(variant.getPrice())
                .comparePrice(variant.getComparePrice())
                .weight(variant.getWeight())
                .stockQuantity(variant.getStockQuantity())
                .active(variant.isActive())
                .build();
    }

    public static ImageResponse toImage(ProductImage image) {
        return ImageResponse.builder()
                .id(image.getId())
                .url(image.getUrl())
                .altText(image.getAltText())
                .sortOrder(image.getSortOrder())
                .primary(image.isPrimary())
                .build();
    }

    public static void applyVariants(Product product, List<VariantRequest> requests) {
        product.getVariants().clear();
        if (requests == null) {
            return;
        }
        for (VariantRequest req : requests) {
            ProductVariant variant = ProductVariant.builder()
                    .product(product)
                    .sku(req.getSku())
                    .size(req.getSize())
                    .color(req.getColor())
                    .price(req.getPrice())
                    .comparePrice(req.getComparePrice())
                    .weight(req.getWeight())
                    .stockQuantity(Objects.requireNonNullElse(req.getStockQuantity(), 0))
                    .active(req.getActive() == null || req.getActive())
                    .build();
            product.getVariants().add(variant);
        }
    }

    public static void applyImages(Product product, List<ImageRequest> requests) {
        product.getImages().clear();
        if (requests == null || requests.isEmpty()) {
            return;
        }
        int index = 0;
        for (ImageRequest req : requests) {
            ProductImage image = ProductImage.builder()
                    .product(product)
                    .url(req.getUrl())
                    .altText(req.getAltText())
                    .sortOrder(req.getSortOrder() != null ? req.getSortOrder() : index)
                    .primary(req.getPrimary() != null ? req.getPrimary() : index == 0)
                    .build();
            product.getImages().add(image);
            index++;
        }
    }
}
