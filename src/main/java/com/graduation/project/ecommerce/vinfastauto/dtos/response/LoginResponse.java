package com.graduation.project.ecommerce.vinfastauto.dtos.response;

import com.graduation.project.ecommerce.vinfastauto.dtos.CustomerDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    @Builder.Default
    private String tokenType = "Bearer";
    private CustomerDto customer;
}
