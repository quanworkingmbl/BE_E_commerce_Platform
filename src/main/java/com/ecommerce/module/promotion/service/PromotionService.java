package com.ecommerce.module.promotion.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.repository.UserRepository;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.promotion.dto.*;
import com.ecommerce.module.promotion.entity.Coupon;
import com.ecommerce.module.promotion.entity.CouponUsage;
import com.ecommerce.module.promotion.enums.DiscountType;
import com.ecommerce.module.promotion.mapper.PromotionMapper;
import com.ecommerce.module.promotion.repository.CouponRepository;
import com.ecommerce.module.promotion.repository.CouponUsageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PromotionService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<CouponResponse> list(Pageable pageable, String search) {
        Page<Coupon> page;
        if (search != null && !search.isBlank()) {
            page = couponRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(
                    search, search, pageable);
        } else {
            page = couponRepository.findAll(pageable);
        }
        return PageResponse.<CouponResponse>builder()
                .content(page.getContent().stream().map(PromotionMapper::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public CouponResponse getById(Long id) {
        return PromotionMapper.toResponse(getCoupon(id));
    }

    @Transactional
    public CouponResponse create(CouponRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (couponRepository.existsByCodeIgnoreCase(code)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Coupon code already exists");
        }
        Coupon coupon = PromotionMapper.toEntity(request);
        coupon.setCode(code);
        return PromotionMapper.toResponse(couponRepository.save(coupon));
    }

    @Transactional
    public CouponResponse update(Long id, CouponRequest request) {
        Coupon coupon = getCoupon(id);
        String code = request.getCode().trim().toUpperCase();
        couponRepository.findByCodeIgnoreCase(code).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessException(ErrorCode.CONFLICT, "Coupon code already exists");
            }
        });
        coupon.setCode(code);
        PromotionMapper.updateEntity(coupon, request);
        return PromotionMapper.toResponse(couponRepository.save(coupon));
    }

    @Transactional
    public void delete(Long id) {
        couponRepository.delete(getCoupon(id));
    }

    @Transactional(readOnly = true)
    public CouponValidateResponse validate(CouponValidateRequest request) {
        return validateCoupon(request.getCode(), request.getOrderAmount(), getCurrentUserId());
    }

    @Transactional(readOnly = true)
    public CouponValidateResponse validateForUser(String code, BigDecimal orderAmount, Long userId) {
        return validateCoupon(code, orderAmount, userId);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateDiscount(String code, BigDecimal orderAmount, Long userId) {
        CouponValidateResponse result = validateCoupon(code, orderAmount, userId);
        if (!result.isValid()) {
            throw new BusinessException(ErrorCode.INVALID_COUPON, result.getMessage());
        }
        return result.getDiscountAmount();
    }

    @Transactional
    public void recordUsage(String code, Long userId) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Coupon not found"));
        coupon.setUsageCount(coupon.getUsageCount() + 1);
        couponRepository.save(coupon);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "User not found"));
        couponUsageRepository.save(CouponUsage.builder().coupon(coupon).user(user).build());
    }

    private CouponValidateResponse validateCoupon(String code, BigDecimal orderAmount, Long userId) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim()).orElse(null);
        if (coupon == null) {
            return invalid(code, "Mã giảm giá không tồn tại");
        }
        if (!coupon.isActive()) {
            return invalid(code, "Mã giảm giá không còn hiệu lực");
        }
        Instant now = Instant.now();
        if (coupon.getStartDate() != null && now.isBefore(coupon.getStartDate())) {
            return invalid(code, "Mã giảm giá chưa có hiệu lực");
        }
        if (coupon.getEndDate() != null && now.isAfter(coupon.getEndDate())) {
            return invalid(code, "Mã giảm giá đã hết hạn");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            return invalid(code, "Mã giảm giá đã hết lượt sử dụng");
        }
        if (userId != null && coupon.getUsageLimitPerUser() != null) {
            long used = couponUsageRepository.countByCouponIdAndUserId(coupon.getId(), userId);
            if (used >= coupon.getUsageLimitPerUser()) {
                return invalid(code, "Bạn đã sử dụng hết lượt cho mã này");
            }
        }
        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            return invalid(code, "Đơn hàng chưa đạt giá trị tối thiểu");
        }

        BigDecimal discount = computeDiscount(coupon, orderAmount);
        return CouponValidateResponse.builder()
                .code(coupon.getCode())
                .name(coupon.getName())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue())
                .discountAmount(discount)
                .finalAmount(orderAmount.subtract(discount).max(BigDecimal.ZERO))
                .valid(true)
                .message("Áp dụng thành công")
                .build();
    }

    private BigDecimal computeDiscount(Coupon coupon, BigDecimal orderAmount) {
        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = orderAmount.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            discount = coupon.getDiscountValue();
        }
        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private CouponValidateResponse invalid(String code, String message) {
        return CouponValidateResponse.builder()
                .code(code)
                .valid(false)
                .message(message)
                .discountAmount(BigDecimal.ZERO)
                .finalAmount(BigDecimal.ZERO)
                .build();
    }

    private Coupon getCoupon(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Coupon not found"));
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        return null;
    }
}
