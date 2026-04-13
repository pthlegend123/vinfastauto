package com.graduation.project.ecommerce.vinfastauto.dtos.request;

import lombok.Data;

@Data
public class OtpVerifyRequest {
    private String phone;
    /** Mã OTP 6 chữ số do người dùng nhập */
    private String otpCode;
}
