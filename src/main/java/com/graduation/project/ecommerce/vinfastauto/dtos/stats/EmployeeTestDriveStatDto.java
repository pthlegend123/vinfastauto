package com.graduation.project.ecommerce.vinfastauto.dtos.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeTestDriveStatDto {
    private String employeeCode;
    private String employeeName;
    private long testDriveCount;
}
