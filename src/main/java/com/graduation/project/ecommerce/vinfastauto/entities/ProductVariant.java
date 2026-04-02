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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Bảng product_variants — các phiên bản (Eco, Plus, ...) của một sản phẩm
 */
@Entity
@Table(name = "product_variants")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "variant_code", unique = true, nullable = false, length = 50)
    private String variantCode;

    @Column(name = "product_code", nullable = false, length = 50)
    private String productCode;

    /** VD: Eco, Plus, President */
    @Column(name = "variant_name", nullable = false, length = 100)
    private String variantName;

    /** VD: "87.7 kWh", "3.5 kWh" */
    @Column(name = "battery_capacity", length = 50)
    private String batteryCapacity;

    /** Quãng đường mỗi lần sạc (km) */
    @Column(name = "range_per_charge")
    private Integer rangePerCharge;

    /** Giá mua đứt (VNĐ) */
    @Column(name = "price", nullable = false, precision = 15, scale = 0)
    private BigDecimal price;

    /** Giá bản thuê pin — nullable */
    @Column(name = "battery_subscription_price", precision = 15, scale = 0)
    private BigDecimal batterySubscriptionPrice;

    // ===== Relationships =====

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_code", referencedColumnName = "product_code",
            insertable = false, updatable = false)
    private Product product;

    @OneToMany(mappedBy = "variant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<VariantColor> colors = new ArrayList<>();
}
