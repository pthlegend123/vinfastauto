package com.graduation.project.ecommerce.vinfastauto.dtos.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeOrderStatDto {
    private String employeeCode;
    private String employeeName;
    private long orderCount;
    private BigDecimal totalRevenue;
}
