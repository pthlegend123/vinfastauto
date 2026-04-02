package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.Product;
import com.graduation.project.ecommerce.vinfastauto.enums.ProductType;
import com.graduation.project.ecommerce.vinfastauto.enums.Status;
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

    List<Product> findByStatus(Status status);

    List<Product> findByTypeAndStatus(ProductType type, Status status);

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.variants v LEFT JOIN FETCH v.colors WHERE p.productCode = :code")
    Optional<Product> findByProductCodeWithVariantsAndColors(@Param("code") String productCode);

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.images WHERE p.productCode = :code")
    Optional<Product> findByProductCodeWithImages(@Param("code") String productCode);
}
