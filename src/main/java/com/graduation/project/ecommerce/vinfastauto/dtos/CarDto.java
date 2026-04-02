package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarDto {

    private Integer id;
    private String productCode;
    private Integer seatingCapacity;
    private String drivetrain;
    private String adasLevel;
    private Integer airbags;
}
