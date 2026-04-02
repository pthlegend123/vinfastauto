package com.graduation.project.ecommerce.vinfastauto.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Bảng cars — thông số kỹ thuật đặc thù của Ô tô VinFast
 * Liên kết với Product qua product_code (FK)
 */
@Entity
@Table(name = "cars")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_code", unique = true, nullable = false, length = 50)
    private String productCode;

    @Column(name = "seating_capacity", nullable = false)
    private Integer seatingCapacity;

    /** VD: AWD, FWD, RWD */
    @Column(name = "drivetrain", length = 50)
    private String drivetrain;

    /** VD: Level 2, Level 2+ */
    @Column(name = "adas_level", length = 50)
    private String adasLevel;

    @Column(name = "airbags")
    private Integer airbags;

    // ===== Relationship =====

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_code", referencedColumnName = "product_code",
            insertable = false, updatable = false)
    private Product product;
}
