package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.VariantColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VariantColorRepository extends JpaRepository<VariantColor, Integer> {

    Optional<VariantColor> findBySku(String sku);

    List<VariantColor> findByVariantCode(String variantCode);

    boolean existsBySku(String sku);
}
