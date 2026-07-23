package com.ecommerce.module.payment.repository;

import com.ecommerce.module.payment.entity.Payment;
import com.ecommerce.module.payment.enums.PaymentTransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTxnRef(String txnRef);

    Optional<Payment> findByOrderId(Long orderId);

    @Query("""
            SELECT p FROM Payment p
            JOIN p.order o
            WHERE (:status IS NULL OR p.status = :status)
              AND (:search IS NULL OR :search = '' OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.txnRef) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:from IS NULL OR p.createdAt >= :from)
              AND (:to IS NULL OR p.createdAt <= :to)
            ORDER BY p.createdAt DESC
            """)
    Page<Payment> searchAdmin(
            @Param("status") PaymentTransactionStatus status,
            @Param("search") String search,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);
}
