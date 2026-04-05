package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSkuDto {
    private String sku;
    private Integer stockQuantity;
    private MasterColorDto color;
    private List<ProductImageDto> images;
}
