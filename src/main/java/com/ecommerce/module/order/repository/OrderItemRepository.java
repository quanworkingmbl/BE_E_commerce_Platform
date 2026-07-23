package com.ecommerce.module.order.repository;

import com.ecommerce.module.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
            SELECT oi FROM OrderItem oi
            JOIN FETCH oi.order o
            JOIN FETCH o.user u
            LEFT JOIN FETCH oi.variant v
            LEFT JOIN FETCH v.product p
            WHERE oi.id = :id AND u.id = :userId
            """)
    Optional<OrderItem> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
