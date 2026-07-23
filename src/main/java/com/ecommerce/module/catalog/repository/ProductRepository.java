package com.ecommerce.module.catalog.repository;

import com.ecommerce.module.catalog.entity.Product;
import com.ecommerce.module.catalog.enums.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);
    boolean existsBySlug(String slug);
    long countByStatus(ProductStatus status);

    @Query("""
            SELECT DISTINCT p FROM Product p
            LEFT JOIN FETCH p.variants
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.brand
            WHERE p.slug = :slug
            """)
    Optional<Product> findDetailedBySlug(String slug);

    @Query("""
            SELECT DISTINCT p FROM Product p
            LEFT JOIN FETCH p.variants
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.brand
            WHERE p.id = :id
            """)
    Optional<Product> findDetailedById(Long id);
}
