package com.ecommerce.module.shipping.repository;

import com.ecommerce.module.shipping.entity.ShippingMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShippingMethodRepository extends JpaRepository<ShippingMethod, Long> {

    List<ShippingMethod> findByActiveTrueOrderBySortOrderAsc();
}
