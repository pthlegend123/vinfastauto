package com.graduation.project.ecommerce.dtos;

import com.graduation.project.ecommerce.enums.ProductType;
import com.graduation.project.ecommerce.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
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
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private CarDto carSpec;
    private MotorcycleDto motorcycleSpec;
    private List<ProductVariantDto> variants;
    private List<ProductImageDto> images;
}
