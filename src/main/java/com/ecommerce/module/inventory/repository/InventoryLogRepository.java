package com.ecommerce.module.inventory.repository;

import com.ecommerce.module.inventory.entity.InventoryLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {

    Page<InventoryLog> findByVariantIdOrderByCreatedAtDesc(Long variantId, Pageable pageable);
}
