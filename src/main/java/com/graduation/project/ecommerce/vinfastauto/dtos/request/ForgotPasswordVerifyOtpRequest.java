package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class ForgotPasswordVerifyOtpRequest {
    private String phone;
    private String otpCode;
}
