package com.graduation.project.ecommerce.vinfastauto.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Bảng product_images — ảnh sản phẩm, có thể gắn với product hoặc variant color cụ thể
 */
@Entity
@Table(name = "product_images")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_code", nullable = false, length = 50)
    private String productCode;

    /** Nullable — nếu null thì là ảnh chung của product */
    @Column(name = "sku", length = 50)
    private String sku;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    /** Đây có phải ảnh thumbnail không? */
    @Column(name = "is_thumbnail")
    @Builder.Default
    private Boolean isThumbnail = false;

    /** Thứ tự hiển thị */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_code", referencedColumnName = "product_code",
            insertable = false, updatable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sku", referencedColumnName = "sku",
            insertable = false, updatable = false)
    private VariantColor variantColor;
}
