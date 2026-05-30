package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductSkuRepository extends JpaRepository<ProductSku, Integer> {
    Optional<ProductSku> findBySku(String sku);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ps FROM ProductSku ps WHERE ps.sku = :sku")
    Optional<ProductSku> findBySkuForUpdate(@Param("sku") String sku);

    boolean existsBySku(String sku);

    Optional<ProductSku> findByVariantCodeAndColorCode(String variantCode, String colorCode);

    long countByStockQuantity(int stockQuantity);

    long countByStockQuantityGreaterThanAndStockQuantityLessThanEqual(int minExclusive, int maxInclusive);
}
