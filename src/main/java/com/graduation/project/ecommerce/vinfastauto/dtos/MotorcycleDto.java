package com.graduation.project.ecommerce.vinfastauto.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MotorcycleDto {

    private Integer id;
    private String productCode;
    private Integer motorPower;
    private String waterproofStandard;
    private Integer trunkVolume;
}
