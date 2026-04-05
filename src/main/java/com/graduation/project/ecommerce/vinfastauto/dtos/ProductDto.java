package com.graduation.project.ecommerce.vinfastauto.dtos;

import com.graduation.project.ecommerce.vinfastauto.enums.ProductType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {

    private Integer id;
    private String productCode;
    private String name;
    private ProductType type;
    private String description;

    private CarDto carSpec;
    private MotorcycleDto motorcycleSpec;
    private List<ProductVariantDto> variants;
}
