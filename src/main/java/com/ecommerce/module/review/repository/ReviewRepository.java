package com.ecommerce.module.review.repository;

import com.ecommerce.module.review.entity.Review;
import com.ecommerce.module.review.enums.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByOrderItemId(Long orderItemId);

    boolean existsByOrderItemId(Long orderItemId);

    Page<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, ReviewStatus status, Pageable pageable);

    Page<Review> findByProductIdAndStatusAndRatingOrderByCreatedAtDesc(
            Long productId, ReviewStatus status, int rating, Pageable pageable);

    @Query("""
            SELECT AVG(r.rating) FROM Review r
            WHERE r.product.id = :productId AND r.status = :status
            """)
    Double avgRatingByProduct(@Param("productId") Long productId, @Param("status") ReviewStatus status);

    long countByProductIdAndStatus(Long productId, ReviewStatus status);

    @Query("""
            SELECT COUNT(r) FROM Review r
            WHERE r.product.id = :productId AND r.status = :status AND r.rating = :rating
            """)
    long countByProductAndRating(
            @Param("productId") Long productId,
            @Param("status") ReviewStatus status,
            @Param("rating") int rating);

    @Query("""
            SELECT r FROM Review r
            JOIN r.user u
            JOIN r.product p
            WHERE (:status IS NULL OR r.status = :status)
              AND (:search IS NULL OR :search = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY r.createdAt DESC
            """)
    Page<Review> searchAdmin(@Param("status") ReviewStatus status, @Param("search") String search, Pageable pageable);
}
