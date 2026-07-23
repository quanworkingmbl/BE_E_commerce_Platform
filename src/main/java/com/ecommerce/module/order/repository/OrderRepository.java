package com.ecommerce.module.order.repository;

import com.ecommerce.module.order.entity.Order;
import com.ecommerce.module.order.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndUserId(Long id, Long userId);

    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("""
            SELECT o FROM Order o
            WHERE (:status IS NULL OR o.status = :status)
              AND (:search IS NULL OR :search = '' OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(o.recipientName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(o.recipientPhone) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:from IS NULL OR o.createdAt >= :from)
              AND (:to IS NULL OR o.createdAt <= :to)
            ORDER BY o.createdAt DESC
            """)
    Page<Order> searchAdmin(
            @Param("status") OrderStatus status,
            @Param("search") String search,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );

    List<Order> findByStatusAndCreatedAtBefore(OrderStatus status, Instant createdAt);
}
