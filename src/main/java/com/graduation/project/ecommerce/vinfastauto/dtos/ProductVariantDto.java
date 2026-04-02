package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantDto {

    private Integer id;
    private String variantCode;
    private String productCode;
    private String variantName;
    private String batteryCapacity;
    private Integer rangePerCharge;
    private BigDecimal price;
    private BigDecimal batterySubscriptionPrice;
    private List<VariantColorDto> colors;
}
