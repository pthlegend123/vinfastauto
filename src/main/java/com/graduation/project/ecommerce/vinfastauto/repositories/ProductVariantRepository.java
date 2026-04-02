package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {

    Optional<ProductVariant> findByVariantCode(String variantCode);

    List<ProductVariant> findByProductCode(String productCode);

    boolean existsByVariantCode(String variantCode);
}
