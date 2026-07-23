package com.ecommerce.module.catalog.repository;

import com.ecommerce.module.catalog.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long>, JpaSpecificationExecutor<Brand> {
    Optional<Brand> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
