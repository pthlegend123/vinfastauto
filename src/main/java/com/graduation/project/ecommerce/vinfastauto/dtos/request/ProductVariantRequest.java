package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Request thêm hoặc cập nhật phiên bản sản phẩm.
 */
@Data
public class ProductVariantRequest {

    private String variantName;
    private String batteryCapacity;
    private Integer rangePerCharge;
    private BigDecimal price;
    private BigDecimal batterySubscriptionPrice;
}
