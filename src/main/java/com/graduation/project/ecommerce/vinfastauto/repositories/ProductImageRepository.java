package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Integer> {

    List<ProductImage> findByProductCode(String productCode);

    List<ProductImage> findByProductCodeAndIsThumbnailTrue(String productCode);

    List<ProductImage> findBySku(String sku);

    List<ProductImage> findByProductCodeOrderByDisplayOrderAsc(String productCode);
}
