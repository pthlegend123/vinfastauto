package com.graduation.project.ecommerce.vinfastauto.repositories;

import com.graduation.project.ecommerce.vinfastauto.entities.MasterColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MasterColorRepository extends JpaRepository<MasterColor, Integer> {
    Optional<MasterColor> findByColorCode(String colorCode);

    boolean existsByColorCode(String colorCode);
}
