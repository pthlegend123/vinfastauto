package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageDto {

    private Integer id;
    private String productCode;
    private String sku;
    private String imageUrl;
    private Boolean isThumbnail;
    private Integer displayOrder;
}
