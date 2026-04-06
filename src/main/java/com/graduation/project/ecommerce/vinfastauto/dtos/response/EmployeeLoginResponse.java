package com.graduation.project.ecommerce.vinfastauto.dtos.response;

import com.graduation.project.ecommerce.vinfastauto.dtos.EmployeeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeLoginResponse {
    private String accessToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private EmployeeDto employee;
}
