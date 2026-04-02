package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VariantColorDto {

    private Integer id;
    private String sku;
    private String variantCode;
    private String colorName;
    private String colorHex;
    private Integer stockQuantity;
}
