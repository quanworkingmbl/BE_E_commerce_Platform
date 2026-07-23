package com.ecommerce.module.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecommerce.module.order.entity.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Repository
public interface ReportAnalyticsRepository extends JpaRepository<Order, Long> {

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0) FROM Payment p
            WHERE p.status = com.ecommerce.module.payment.enums.PaymentTransactionStatus.COMPLETED
              AND (:from IS NULL OR p.paidAt >= :from)
              AND (:to IS NULL OR p.paidAt <= :to)
            """)
    BigDecimal sumCompletedPayments(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT COUNT(o) FROM Order o
            WHERE o.status <> com.ecommerce.module.order.enums.OrderStatus.CANCELLED
              AND (:from IS NULL OR o.createdAt >= :from)
              AND (:to IS NULL OR o.createdAt <= :to)
            """)
    long countOrders(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT COUNT(o) FROM Order o
            WHERE o.status = com.ecommerce.module.order.enums.OrderStatus.PENDING_PAYMENT
            """)
    long countPendingOrders();

    @Query("""
            SELECT COUNT(DISTINCT o.user.id) FROM Order o
            WHERE o.status <> com.ecommerce.module.order.enums.OrderStatus.CANCELLED
            """)
    long countDistinctCustomers();

    @Query(value = """
            SELECT TO_CHAR(p.paid_at, 'YYYY-MM') AS month,
                   COALESCE(SUM(p.amount), 0) AS revenue,
                   COUNT(DISTINCT p.order_id) AS order_count
            FROM payments p
            WHERE p.status = 'COMPLETED'
              AND EXTRACT(YEAR FROM p.paid_at) = :year
            GROUP BY TO_CHAR(p.paid_at, 'YYYY-MM')
            ORDER BY month
            """, nativeQuery = true)
    List<Object[]> revenueByMonth(@Param("year") int year);

    @Query(value = """
            SELECT oi.product_name, oi.sku,
                   COALESCE(SUM(oi.quantity), 0) AS qty,
                   COALESCE(SUM(oi.line_total), 0) AS revenue
            FROM order_items oi
            JOIN orders o ON o.id = oi.order_id
            WHERE o.status NOT IN ('CANCELLED', 'PENDING_PAYMENT')
              AND (:from IS NULL OR o.created_at >= :from)
              AND (:to IS NULL OR o.created_at <= :to)
            GROUP BY oi.product_name, oi.sku
            ORDER BY qty DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> topProducts(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("limit") int limit);

    @Query(value = """
            SELECT v.id, v.sku, p.name, v.stock_quantity, v.low_stock_threshold
            FROM product_variants v
            JOIN products p ON p.id = v.product_id
            WHERE v.stock_quantity <= v.low_stock_threshold
            ORDER BY v.stock_quantity ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> lowStockItems(@Param("limit") int limit);

    @Query(value = """
            SELECT COUNT(*) FROM product_variants v
            WHERE v.stock_quantity <= v.low_stock_threshold
            """, nativeQuery = true)
    long countLowStock();
}
