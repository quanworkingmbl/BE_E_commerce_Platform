package com.ecommerce.module.cart.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.cart.dto.*;
import com.ecommerce.module.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get current user cart")
    public ApiResponse<CartResponse> getCart() {
        return ApiResponse.ok(cartService.getCart());
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart")
    public ApiResponse<CartResponse> addItem(@Valid @RequestBody AddCartItemRequest request) {
        return ApiResponse.ok(cartService.addItem(request), "Item added");
    }

    @PatchMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ApiResponse<CartResponse> updateItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return ApiResponse.ok(cartService.updateItem(itemId, request), "Item updated");
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove cart item")
    public ApiResponse<CartResponse> removeItem(@PathVariable Long itemId) {
        return ApiResponse.ok(cartService.removeItem(itemId), "Item removed");
    }

    @DeleteMapping
    @Operation(summary = "Clear cart")
    public ApiResponse<CartResponse> clearCart() {
        return ApiResponse.ok(cartService.clearCart(), "Cart cleared");
    }

    @PostMapping("/coupon")
    @Operation(summary = "Apply coupon to cart")
    public ApiResponse<CartResponse> applyCoupon(@Valid @RequestBody ApplyCouponRequest request) {
        return ApiResponse.ok(cartService.applyCoupon(request), "Coupon applied");
    }

    @DeleteMapping("/coupon")
    @Operation(summary = "Remove coupon from cart")
    public ApiResponse<CartResponse> removeCoupon() {
        return ApiResponse.ok(cartService.removeCoupon(), "Coupon removed");
    }
}
