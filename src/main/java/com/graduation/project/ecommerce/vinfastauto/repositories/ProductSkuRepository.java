package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.ProductSku;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductSkuRepository extends JpaRepository<ProductSku, Integer> {
    Optional<ProductSku> findBySku(String sku);

    boolean existsBySku(String sku);

    Optional<ProductSku> findByVariantCodeAndColorCode(String variantCode, String colorCode);
}
