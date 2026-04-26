package com.graduation.project.ecommerce.vinfastauto.dtos.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatsDto {
    private List<ProductOrderStatDto> productOrders;
    private List<ProductTestDriveStatDto> productTestDrives;
}
