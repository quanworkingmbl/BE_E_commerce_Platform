package com.ecommerce.module.cart.mapper;

import com.ecommerce.module.cart.dto.CartItemResponse;
import com.ecommerce.module.cart.dto.CartResponse;
import com.ecommerce.module.cart.entity.Cart;
import com.ecommerce.module.cart.entity.CartItem;
import com.ecommerce.module.catalog.entity.Product;
import com.ecommerce.module.catalog.entity.ProductImage;
import com.ecommerce.module.catalog.entity.ProductVariant;

import java.math.BigDecimal;
import java.util.Comparator;

public final class CartMapper {

    private CartMapper() {
    }

    public static CartResponse toResponse(Cart cart, BigDecimal discountAmount) {
        var items = cart.getItems().stream()
                .map(CartMapper::toItemResponse)
                .toList();
        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int itemCount = items.stream().mapToInt(CartItemResponse::getQuantity).sum();
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO);

        return CartResponse.builder()
                .id(cart.getId())
                .items(items)
                .itemCount(itemCount)
                .subtotal(subtotal)
                .couponCode(cart.getCouponCode())
                .discountAmount(discount)
                .total(total)
                .build();
    }

    public static CartItemResponse toItemResponse(CartItem item) {
        ProductVariant variant = item.getVariant();
        Product product = variant.getProduct();
        String imageUrl = product.getImages().stream()
                .sorted(Comparator.comparing(ProductImage::isPrimary).reversed()
                        .thenComparing(ProductImage::getSortOrder))
                .map(ProductImage::getUrl)
                .findFirst()
                .orElse(null);

        BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        return CartItemResponse.builder()
                .id(item.getId())
                .variantId(variant.getId())
                .sku(variant.getSku())
                .productName(product.getName())
                .productSlug(product.getSlug())
                .imageUrl(imageUrl)
                .size(variant.getSize())
                .color(variant.getColor())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .lineTotal(lineTotal)
                .availableStock(variant.getStockQuantity())
                .build();
    }
}
