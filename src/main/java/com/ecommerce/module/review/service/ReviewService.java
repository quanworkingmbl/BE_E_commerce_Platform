package com.ecommerce.module.review.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.catalog.entity.Product;
import com.ecommerce.module.catalog.repository.ProductRepository;
import com.ecommerce.module.order.entity.OrderItem;
import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.repository.OrderItemRepository;
import com.ecommerce.module.review.dto.*;
import com.ecommerce.module.review.entity.Review;
import com.ecommerce.module.review.enums.ReviewStatus;
import com.ecommerce.module.review.mapper.ReviewMapper;
import com.ecommerce.module.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    @Transactional
    public ReviewSummaryResponse createReview(CreateReviewRequest request) {
        Long userId = getCurrentUserId();
        OrderItem orderItem = orderItemRepository.findByIdAndUserId(request.getOrderItemId(), userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order item not found"));

        var order = orderItem.getOrder();
        if (order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.REVIEW_NOT_ALLOWED, "Chỉ đánh giá được sản phẩm đã giao");
        }
        if (reviewRepository.existsByOrderItemId(orderItem.getId())) {
            throw new BusinessException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }
        if (orderItem.getVariant() == null || orderItem.getVariant().getProduct() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Sản phẩm không hợp lệ");
        }

        Product product = orderItem.getVariant().getProduct();
        Review review = Review.builder()
                .user(order.getUser())
                .order(order)
                .orderItem(orderItem)
                .product(product)
                .variant(orderItem.getVariant())
                .rating(request.getRating())
                .content(request.getContent())
                .status(ReviewStatus.PENDING)
                .build();
        return ReviewMapper.toSummary(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public ProductReviewsResponse getProductReviews(Long productId, Integer rating, Pageable pageable) {
        productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Product not found"));

        Page<Review> page = rating != null
                ? reviewRepository.findByProductIdAndStatusAndRatingOrderByCreatedAtDesc(
                        productId, ReviewStatus.APPROVED, rating, pageable)
                : reviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(
                        productId, ReviewStatus.APPROVED, pageable);

        Double avg = reviewRepository.avgRatingByProduct(productId, ReviewStatus.APPROVED);
        long total = reviewRepository.countByProductIdAndStatus(productId, ReviewStatus.APPROVED);

        Map<String, Long> distribution = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            distribution.put(String.valueOf(star),
                    reviewRepository.countByProductAndRating(productId, ReviewStatus.APPROVED, star));
        }

        return ProductReviewsResponse.builder()
                .stats(ProductReviewsResponse.Stats.builder()
                        .totalReviews(total)
                        .avgRating(avg != null ? avg : 0.0)
                        .ratingDistribution(distribution)
                        .build())
                .reviews(page.getContent().stream()
                        .map(r -> ProductReviewsResponse.Item.builder()
                                .id(r.getId())
                                .rating(r.getRating())
                                .content(r.getContent())
                                .customerName(maskName(r.getUser().getFullName()))
                                .createdAt(r.getCreatedAt())
                                .build())
                        .toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewSummaryResponse> listAdmin(ReviewStatus status, String search, Pageable pageable) {
        Page<Review> page = reviewRepository.searchAdmin(status, search, pageable);
        return PageResponse.<ReviewSummaryResponse>builder()
                .content(page.getContent().stream().map(ReviewMapper::toSummary).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional
    public ReviewSummaryResponse moderateReview(Long id, ModerateReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Review not found"));
        ReviewStatus newStatus;
        try {
            newStatus = ReviewStatus.valueOf(request.getStatus());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Invalid review status");
        }
        if (newStatus != ReviewStatus.APPROVED && newStatus != ReviewStatus.REJECTED) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Status must be APPROVED or REJECTED");
        }
        review.setStatus(newStatus);
        review.setAdminNote(request.getAdminNote());
        review.setModeratedAt(Instant.now());
        return ReviewMapper.toSummary(reviewRepository.save(review));
    }

    private String maskName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "Khách hàng";
        }
        if (fullName.length() <= 2) {
            return fullName.charAt(0) + "*";
        }
        return fullName.charAt(0) + "***" + fullName.charAt(fullName.length() - 1);
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
}
