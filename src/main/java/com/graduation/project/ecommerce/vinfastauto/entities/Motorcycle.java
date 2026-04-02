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
 * Bảng motorcycles — thông số kỹ thuật đặc thù của Xe máy điện VinFast
 * Liên kết với Product qua product_code (FK)
 */
@Entity
@Table(name = "motorcycles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Motorcycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_code", unique = true, nullable = false, length = 50)
    private String productCode;

    /** Công suất mô-tơ (Watt) */
    @Column(name = "motor_power")
    private Integer motorPower;

    /** Chuẩn chống nước, VD: IP67 */
    @Column(name = "waterproof_standard", length = 50)
    private String waterproofStandard;

    /** Thể tích cốp (Lít) */
    @Column(name = "trunk_volume")
    private Integer trunkVolume;

    // ===== Relationship =====

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_code", referencedColumnName = "product_code",
            insertable = false, updatable = false)
    private Product product;
}
