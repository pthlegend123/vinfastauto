package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.enums.ProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    Optional<Product> findByProductCode(String productCode);

    boolean existsByProductCode(String productCode);

    List<Product> findByType(ProductType type);

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM Product p
            LEFT JOIN p.variants v
            LEFT JOIN v.skus s
            LEFT JOIN s.color c
            WHERE (:search IS NULL OR :search = ''
                OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(v.variantCode, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(v.variantName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(s.sku, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.colorName, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Product> searchInternalProducts(@Param("search") String search, Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM Product p
            JOIN p.variants v
            JOIN v.skus s
            LEFT JOIN s.color c
            WHERE s.stockQuantity <= 0
              AND (:search IS NULL OR :search = ''
                OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(v.variantCode, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(v.variantName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(s.sku, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.colorName, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Product> searchInternalProductsOutOfStock(@Param("search") String search, Pageable pageable);

    @Query("""
            SELECT DISTINCT p FROM Product p
            JOIN p.variants v
            JOIN v.skus s
            LEFT JOIN s.color c
            WHERE s.stockQuantity > 0
              AND s.stockQuantity <= :threshold
              AND (:search IS NULL OR :search = ''
                OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(v.variantCode, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(v.variantName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(s.sku, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(COALESCE(c.colorName, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Product> searchInternalProductsLowStock(
            @Param("search") String search,
            @Param("threshold") int threshold,
            Pageable pageable
    );
}
