package com.ecommerce.module.cart.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.repository.UserRepository;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.cart.dto.*;
import com.ecommerce.module.cart.entity.Cart;
import com.ecommerce.module.cart.entity.CartItem;
import com.ecommerce.module.cart.mapper.CartMapper;
import com.ecommerce.module.cart.repository.CartRepository;
import com.ecommerce.module.catalog.entity.ProductVariant;
import com.ecommerce.module.catalog.enums.ProductStatus;
import com.ecommerce.module.catalog.repository.ProductVariantRepository;
import com.ecommerce.module.promotion.service.PromotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
    private final PromotionService promotionService;

    @Transactional(readOnly = true)
    public CartResponse getCart() {
        Cart cart = getOrCreateCart();
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse addItem(AddCartItemRequest request) {
        Cart cart = getOrCreateCart();
        ProductVariant variant = getActiveVariant(request.getVariantId());
        validateStock(variant, request.getQuantity());

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variant.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            int newQty = existing.getQuantity() + request.getQuantity();
            validateStock(variant, newQty);
            existing.setQuantity(newQty);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .variant(variant)
                    .quantity(request.getQuantity())
                    .unitPrice(variant.getPrice())
                    .build();
            cart.getItems().add(item);
        }

        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse updateItem(Long itemId, UpdateCartItemRequest request) {
        Cart cart = getOrCreateCart();
        CartItem item = findItem(cart, itemId);
        validateStock(item.getVariant(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long itemId) {
        Cart cart = getOrCreateCart();
        CartItem item = findItem(cart, itemId);
        cart.getItems().remove(item);
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse clearCart() {
        Cart cart = getOrCreateCart();
        cart.getItems().clear();
        cart.setCouponCode(null);
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse applyCoupon(ApplyCouponRequest request) {
        Cart cart = getOrCreateCart();
        BigDecimal subtotal = calculateSubtotal(cart);
        if (subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Giỏ hàng trống");
        }
        var validation = promotionService.validateForUser(
                request.getCode(), subtotal, getCurrentUserId());
        if (!validation.isValid()) {
            throw new BusinessException(ErrorCode.INVALID_COUPON, validation.getMessage());
        }
        cart.setCouponCode(validation.getCode());
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse removeCoupon() {
        Cart cart = getOrCreateCart();
        cart.setCouponCode(null);
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    private CartResponse buildResponse(Cart cart) {
        BigDecimal subtotal = calculateSubtotal(cart);
        BigDecimal discount = BigDecimal.ZERO;
        if (cart.getCouponCode() != null && !cart.getCouponCode().isBlank()
                && subtotal.compareTo(BigDecimal.ZERO) > 0) {
            var validation = promotionService.validateForUser(
                    cart.getCouponCode(), subtotal, getCurrentUserId());
            if (validation.isValid()) {
                discount = validation.getDiscountAmount();
            } else {
                cart.setCouponCode(null);
                cartRepository.save(cart);
            }
        }
        return CartMapper.toResponse(cart, discount);
    }

    private BigDecimal calculateSubtotal(Cart cart) {
        return cart.getItems().stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Cart getOrCreateCart() {
        Long userId = getCurrentUserId();
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "User not found"));
                    Cart cart = Cart.builder().user(user).build();
                    return cartRepository.save(cart);
                });
    }

    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Cart item not found"));
    }

    private ProductVariant getActiveVariant(Long variantId) {
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Variant not found"));
        if (!variant.isActive()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Variant is not available");
        }
        if (variant.getProduct().getStatus() != ProductStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Product is not available");
        }
        return variant;
    }

    private void validateStock(ProductVariant variant, int quantity) {
        if (quantity > variant.getStockQuantity()) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK,
                    "Chỉ còn " + variant.getStockQuantity() + " sản phẩm trong kho");
        }
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
}
