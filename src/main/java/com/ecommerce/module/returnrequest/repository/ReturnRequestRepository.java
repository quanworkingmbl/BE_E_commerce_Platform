package com.ecommerce.module.returnrequest.repository;

import com.ecommerce.module.returnrequest.entity.ReturnRequest;
import com.ecommerce.module.returnrequest.enums.ReturnStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    Page<ReturnRequest> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Optional<ReturnRequest> findByIdAndUserId(Long id, Long userId);

    boolean existsByOrderIdAndStatusIn(Long orderId, Collection<ReturnStatus> statuses);

    @Query("""
            SELECT r FROM ReturnRequest r
            JOIN r.order o
            JOIN r.user u
            WHERE (:status IS NULL OR r.status = :status)
              AND (:search IS NULL OR :search = '' OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY r.createdAt DESC
            """)
    Page<ReturnRequest> searchAdmin(
            @Param("status") ReturnStatus status,
            @Param("search") String search,
            Pageable pageable);

    List<ReturnRequest> findByOrderId(Long orderId);
}
