package com.graduation.project.ecommerce.vinfastauto.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Bảng variant_colors — màu sắc & tồn kho của từng phiên bản
 */
@Entity
@Table(name = "variant_colors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VariantColor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Mã lưu kho (SKU) dùng làm unique identifier cuối cùng */
    @Column(name = "sku", unique = true, nullable = false, length = 50)
    private String sku;

    @Column(name = "variant_code", nullable = false, length = 50)
    private String variantCode;

    @Column(name = "color_name", nullable = false, length = 50)
    private String colorName;

    /** Mã màu HEX, VD: #1E90FF */
    @Column(name = "color_hex", length = 10)
    private String colorHex;

    @Column(name = "stock_quantity")
    @Builder.Default
    private Integer stockQuantity = 0;

    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_code", referencedColumnName = "variant_code",
            insertable = false, updatable = false)
    private ProductVariant variant;

    @OneToMany(mappedBy = "variantColor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ProductImage> images = new ArrayList<>();
}
