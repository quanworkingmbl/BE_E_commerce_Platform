package com.ecommerce.module.notification.repository;

import com.ecommerce.module.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("""
            SELECT n FROM Notification n
            WHERE n.user.id = :userId
              AND (:category IS NULL OR n.category = :category)
              AND (:read IS NULL OR n.read = :read)
            ORDER BY n.createdAt DESC
            """)
    Page<Notification> searchByUser(
            @Param("userId") Long userId,
            @Param("category") com.ecommerce.module.notification.enums.NotificationCategory category,
            @Param("read") Boolean read,
            Pageable pageable);

    long countByUserIdAndReadFalse(Long userId);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.user.id = :userId AND n.read = false")
    int markAllRead(@Param("userId") Long userId);
}
